# Car Insurance Microservices

A Spring Boot microservices reference architecture for a car insurance company, modeled on
[spring-petclinic-microservices](https://github.com/spring-petclinic/spring-petclinic-microservices).

## Services

| Service | Port | Role |
|---|---|---|
| `config-server` | 8888 | Spring Cloud Config — centralized configuration |
| `discovery-server` | 8761 | Netflix Eureka — service registry |
| `admin-server` | 9090 | Spring Boot Admin — monitoring dashboard for all services |
| `api-gateway` | 8080 | Spring Cloud Gateway — single entry point, routes `/api/*` to backend services |
| `customers-service` | 8081 | Policyholder profiles + their vehicles |
| `policies-service` | 8082 | Insurance policies — coverage, premium, deductible, status |
| `agents-service` | 8083 | Directory of licensed insurance agents |
| `claims-service` | 8084 | Claims filed against a policy; calls policies-service and agents-service via Feign with Resilience4j circuit breakers |
| `genai-service` | 8085 | Conversational claims/policy Q&A assistant (Spring AI + OpenAI), orchestrates REST calls across the other services |

Plus observability: **Zipkin** (9411, tracing), **Prometheus** (9091, metrics), **Grafana** (3030, dashboards).

## Domain model

- A **PolicyHolder** owns one or more **Vehicles** (`customers-service`).
- A **Policy** covers one policyholder's vehicle with a coverage type, premium, and deductible (`policies-service`).
- A **Claim** is filed against a policy after an incident, tracked through a status workflow
  (`FILED → UNDER_REVIEW → APPROVED/DENIED → PAID/CLOSED`) and optionally assigned to an **Agent** (`claims-service`, `agents-service`).
- `genai-service` has no database of its own — it's a stateless orchestrator that answers natural-language
  questions by pulling context from the other services and passing it to an LLM.

## Running locally (no Docker)

Requires JDK 17+ and Maven. Start services in this order (each in its own terminal), or just start
`config-server` and `discovery-server` first, then the rest in any order:

```bash
cd config-server && mvn spring-boot:run
cd discovery-server && mvn spring-boot:run
cd admin-server && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
cd customers-service && mvn spring-boot:run
cd policies-service && mvn spring-boot:run
cd agents-service && mvn spring-boot:run
cd claims-service && mvn spring-boot:run
cd genai-service && mvn spring-boot:run
```

Each domain service uses an in-memory HSQLDB database seeded from `data.sql` on startup — no external
database needed by default. Check registration at http://localhost:8761 and http://localhost:9090.

## Running with Docker Compose

```bash
mvn -DskipTests clean package
docker compose up --build
```

This builds all 9 service images plus Zipkin, Prometheus, and Grafana. Set `OPENAI_API_KEY` in your
environment first if you want `genai-service` to make real LLM calls — without it, the service still
starts (it just returns an auth error from OpenAI when `/chat` is called).

## Trying it end to end (through the gateway, port 8080)

```bash
# Create a policyholder
curl -X POST http://localhost:8080/api/customers/policyholders \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jordan","lastName":"Lee","email":"jordan@example.com","state":"TX"}'

# Add a vehicle
curl -X POST http://localhost:8080/api/customers/policyholders/1/vehicles \
  -H "Content-Type: application/json" \
  -d '{"vin":"1FTFW1ET1EFA12345","make":"Ford","model":"F-150","year":2020}'

# Issue a policy
curl -X POST http://localhost:8080/api/policies/policies \
  -H "Content-Type: application/json" \
  -d '{"policyHolderId":1,"vehicleId":1,"coverageType":"FULL","premiumAmount":110.00,"deductible":500.00,"effectiveDate":"2026-01-01","expirationDate":"2026-12-31"}'

# File a claim (claims-service validates the policy via a Feign call to policies-service)
curl -X POST http://localhost:8080/api/claims/claims \
  -H "Content-Type: application/json" \
  -d '{"policyId":1,"policyHolderId":1,"vehicleId":1,"incidentDate":"2026-07-01","description":"Hail damage"}'

# Ask the assistant about a policyholder's coverage and claims
curl -X POST http://localhost:8080/api/genai/chat/policyholders/1 \
  -H "Content-Type: application/json" \
  -d '{"message":"What does my policy cover and do I have any open claims?"}'
```

## Switching to MySQL

Each domain service ships a `mysql` Spring profile (see its `application.yml`) pointing at
`jdbc:mysql://${MYSQL_HOST:localhost}:3306/<service>-db`. Point it at your own MySQL instance and
activate with `SPRING_PROFILES_ACTIVE=mysql`; `docker-compose.yml` does not provision MySQL containers
by default (HSQLDB in-memory is the default for the demo).

## Resilience

`claims-service` is the intentional demo of cross-service fan-out: filing or inspecting a claim calls
`policies-service` and `agents-service` over Feign, wrapped in Resilience4j circuit breakers
(`spring.cloud.openfeign.circuitbreaker.enabled: true`). If either dependency is down, the circuit opens
and a fallback bean returns a degraded response instead of failing the whole request. Watch it trip via
`GET /actuator/circuitbreakers` and `/actuator/circuitbreakerevents` on `claims-service`, or in Grafana.

## Notes / demo-scope simplifications

- Seed data (`data.sql` in each service) is entirely synthetic — do not put real PII in it.
- VIN format is validated with a basic 17-character regex at the API boundary (`customers-service`); no checksum validation.
- Money fields use `BigDecimal`, not floating point.
- State-specific coverage minimums and real insurance regulation are out of scope — `PolicyHolder.state`
  and `Agent.licensedStates` exist as fields but no regulatory logic is implemented.
- `genai-service`'s Feign fallbacks return empty/placeholder data rather than distinguishing "service down"
  from "not found" — acceptable for a reference project, not production-grade error handling.
