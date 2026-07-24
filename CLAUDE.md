# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A 9-module Spring Boot microservices reference architecture for a car insurance company, modeled on
[spring-petclinic-microservices](https://github.com/spring-petclinic/spring-petclinic-microservices).
Spring Boot 4.0.1, Spring Cloud 2025.1.0, Java 17, Maven multi-module build.

## Commands

Use the Maven Wrapper (`mvnw`/`mvnw.cmd`) — no local Maven install required.

```bash
# Build everything (from repo root)
./mvnw clean package              # full build + fat jars in each module's target/
./mvnw -DskipTests clean package  # skip tests
./mvnw -pl claims-service package # build a single module (and its deps if -am is added)

# Run a single service locally
cd claims-service && ../mvnw spring-boot:run

# Docker Compose (build jars first, Dockerfiles just COPY target/*.jar)
./mvnw -DskipTests clean package
docker compose build            # or: docker compose build <service-name>
docker compose up -d            # or add specific service names to start/restart just those
docker compose logs -f <service-name>

# Check a resolved dependency tree / property namespace when something doesn't wire up
cd <service> && ../mvnw dependency:tree
```

There are no test source directories yet (`src/test` doesn't exist in any module) — `mvn test`/`verify`
currently no-ops. The CI workflow (`.github/workflows/maven-build.yml`) runs `mvn -B verify`.

Local run order matters somewhat: `config-server` and `discovery-server` should be up first since every
other service does `spring.config.import: optional:configserver:...` and registers with Eureka on boot —
but both imports are `optional:`, so services still start fine without them, just without centralized
config/discovery until those come up. In Docker Compose, service configs additionally have a `docker`
Spring profile (`SPRING_PROFILES_ACTIVE=docker`) that points at container hostnames (`config-server`,
`discovery-server`) instead of `localhost`.

## Architecture

**Module list** (each is a self-contained Maven module: own `pom.xml`, `Dockerfile`, `application.yml`):
- Infra: `config-server` (8888), `discovery-server`/Eureka (8761), `admin-server` (9090), `api-gateway` (8080)
- Domain: `customers-service` (8081), `policies-service` (8082), `agents-service` (8083), `claims-service` (8084), `genai-service` (8085)

**Domain model / service boundaries** — this is the part that isn't obvious from any single file:
- `customers-service` owns `PolicyHolder` + nested `Vehicle` (one-to-many, vehicles cascade with the holder).
- `policies-service` owns `Policy` (coverage type, premium, deductible, status) — deliberately a separate
  bounded context from `customers-service`, not folded in, to demonstrate cross-service REST calls.
- `agents-service` is a flat directory of `Agent`s (licensed states, product lines) — no relation to claims
  beyond `Claim.agentId` being an opaque foreign reference.
- `claims-service` owns `Claim`, referencing `policyId`/`policyHolderId`/`vehicleId`/`agentId` by ID only
  (no shared entities across services — every service defines its own DTOs for what it needs from others).
  This is the one service that calls out to others: `PolicyClient`/`AgentClient` (Spring Cloud OpenFeign)
  hit `policies-service`/`agents-service`, each with a `@Component`-registered fallback class
  (`PolicyClientFallback`/`AgentClientFallback`) wired via Resilience4j circuit breakers.
- `genai-service` owns no database — it's a stateless orchestrator. `ChatController` calls
  `CustomersClient`/`PoliciesClient`/`ClaimsClient` (Feign) to build context, then prompts a Spring AI
  `ChatClient` (OpenAI-backed). No `OPENAI_API_KEY` is configured by default; without one, requests get a
  clean `502` from `ChatExceptionHandler` rather than a raw stack trace.
- `api-gateway` (Spring Cloud Gateway, WebFlux) is the single entry point: routes are `/api/customers/**`,
  `/api/policies/**`, `/api/agents/**`, `/api/claims/**`, `/api/genai/**`, each `StripPrefix=2` before
  forwarding to the corresponding service (e.g. `/api/customers/policyholders/1` → `customers-service`'s
  `/policyholders/1`). Every route also carries a `CircuitBreaker` filter with `fallbackUri: forward:/fallback`.

**Cross-cutting config gotchas specific to this Spring Boot 4 / Spring Cloud 2025.1.0 combo** (these bit us
during initial setup — check them first if something doesn't wire up the way older Spring Cloud docs say):
- Feign's circuit-breaker property is `spring.cloud.openfeign.circuitbreaker.enabled`, **not**
  `feign.circuitbreaker.enabled` (that namespace no longer exists; unrecognized properties are silently
  ignored, not rejected).
- Zipkin export is `management.tracing.export.zipkin.endpoint`, **not** `management.zipkin.tracing.endpoint`
  (deprecated since Boot 3.2, non-functional in 4.x). Requires the `spring-boot-starter-zipkin` dependency
  (pulls in `spring-boot-zipkin` autoconfig) — the older manual `micrometer-tracing-bridge-brave` +
  `zipkin-reporter-brave` combo compiles fine but never actually ships spans anywhere.
- `spring-boot-maven-plugin` must be declared under the parent's actual `<build><plugins>` (inherited by all
  children), not just `<pluginManagement>` — otherwise `package` produces a thin, non-executable jar with no
  error or warning.
- Spring Boot Admin's version must track the Spring Boot version being used (`admin-server` pins
  `spring-boot-admin.version` to `4.0.1`, matching the parent's Spring Boot version) — mismatched versions
  fail at runtime with classpath/reflection errors, not at build time.
- `spring.config.import: configserver:...` must be `optional:configserver:...` in every profile block
  (including the `docker` profile) or a config-server that isn't up yet crashes the importing service
  instead of falling back to local `application.yml` defaults.
- JPA relationships/`@ElementCollection`s that get serialized directly in a controller response need
  `fetch = FetchType.EAGER` — `spring.jpa.open-in-view: false` is set everywhere, so a lazy collection
  touched after the request-scoped session closes throws `LazyInitializationException` (see
  `PolicyHolder.vehicles`, `Agent.licensedStates`/`productLines` for the pattern).

Each domain service defaults to an in-memory HSQLDB seeded from `data.sql` on every restart (data does not
persist across container/process restarts). A `mysql` Spring profile exists per service for a persistent
alternative but isn't wired into `docker-compose.yml` by default.
