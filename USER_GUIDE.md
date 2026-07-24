# User Guide: Car Insurance Microservices

Step-by-step instructions to configure, build, and run the full stack — either as plain Java processes
or as a Docker Compose stack — and to exercise the system end to end once it's up.

## 1. Prerequisites

| Tool | Version | Needed for |
|---|---|---|
| JDK | 17+ | Building and running any service |
| Maven | none needed — use the bundled `mvnw` / `mvnw.cmd` | Building |
| Docker Desktop | recent, daemon running | Running the full stack via `docker compose` |
| curl (or Postman/similar) | any | Exercising the REST APIs |

You do **not** need Maven installed separately — the repo ships the Maven Wrapper
(`mvnw`, `mvnw.cmd`, `.mvn/wrapper/`), which downloads a pinned Maven version on first run.

No external database is required by default — every service uses an in-memory HSQLDB database seeded
with sample data on startup.

## 2. Project layout

```
car-insurance-microservices/
├── pom.xml                  # parent aggregator (Spring Boot 4.0.1 / Spring Cloud 2025.1.0 / Java 17)
├── mvnw, mvnw.cmd            # Maven Wrapper — use these instead of a system `mvn`
├── docker-compose.yml        # full stack: 9 services + Zipkin + Prometheus + Grafana
├── docker/                   # Prometheus scrape config + Grafana datasource provisioning
├── config-server/            # Spring Cloud Config (8888)
├── discovery-server/         # Eureka registry (8761)
├── admin-server/             # Spring Boot Admin dashboard (9090)
├── api-gateway/               # Spring Cloud Gateway, single entry point (8080) + static web portal
├── customers-service/         # Policyholders + vehicles (8081)
├── policies-service/          # Insurance policies (8082)
├── agents-service/            # Insurance agent directory (8083)
├── claims-service/            # Claims, calls policies/agents via Feign (8084)
└── genai-service/             # AI chat assistant, calls the domain services (8085)
```

Each service module is self-contained: its own `pom.xml`, `Dockerfile`, and `src/main/resources/application.yml`.

`api-gateway` additionally ships a small static web portal under `src/main/resources/static/` (plain
HTML/CSS/JS, no build step — Spring Boot serves it directly) that gives you a browser UI over the same
`/api/**` routes described below. See §7.

## 3. Configuration

### 3.1 Environment variables

| Variable | Default | Used by | Purpose |
|---|---|---|---|
| `OPENAI_API_KEY` | `demo-key-not-set` | `genai-service` | Real OpenAI API key for the `/chat` endpoints. Without it, the service still starts; chat requests return a clean `502` explaining the key is missing. |
| `CONFIG_SERVER_URL` | `http://localhost:8888/` | all services except config/discovery | Where to pull centralized config from (rarely needs changing locally). |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | all services | Service registry URL. |
| `ZIPKIN_HOST` | `localhost` | services with tracing | Zipkin collector host. |
| `MYSQL_HOST` / `MYSQL_USER` / `MYSQL_PASSWORD` | `localhost` / `root` / `root` | domain services, only under the `mysql` profile | See §11. |

When running via Docker Compose, `docker-compose.yml` already sets `SPRING_PROFILES_ACTIVE=docker` and the
container-network hostnames for you — you generally only need to set `OPENAI_API_KEY` yourself.

### 3.2 Spring profiles

Each domain/infra service's `application.yml` defines three profile blocks:

- **default** (no profile) — for running directly on your machine: HSQLDB in-memory, `localhost` URLs.
- **`docker`** — activated automatically inside Docker Compose: same HSQLDB, but points at container
  hostnames (`config-server`, `discovery-server`, `zipkin`) instead of `localhost`.
- **`mysql`** — opt-in, points each service at a MySQL database instead of HSQLDB (see §11).

## 4. Option A — Run locally with Maven (no Docker)

Useful for iterating on one service at a time with fast restarts.

1. Open a terminal at the repo root and confirm the wrapper works:
   ```bash
   ./mvnw -v          # macOS/Linux
   .\mvnw.cmd -v       # Windows PowerShell
   ```
   First run downloads Maven itself — subsequent runs are fast.

2. Build everything once so all modules are compiled:
   ```bash
   ./mvnw clean package -DskipTests
   ```

3. Start the infrastructure services first, **each in its own terminal**, in this order:
   ```bash
   cd config-server      && ../mvnw spring-boot:run
   cd discovery-server    && ../mvnw spring-boot:run
   cd admin-server        && ../mvnw spring-boot:run
   cd api-gateway         && ../mvnw spring-boot:run
   ```
   Wait for `discovery-server` to print `Started DiscoveryServerApplication` before starting the others —
   `config.import` is `optional:`, so services still start without it, but registration is smoother if
   Eureka is already up.

4. Start the domain services, in any order, again each in its own terminal:
   ```bash
   cd customers-service && ../mvnw spring-boot:run
   cd policies-service   && ../mvnw spring-boot:run
   cd agents-service      && ../mvnw spring-boot:run
   cd claims-service      && ../mvnw spring-boot:run
   cd genai-service        && ../mvnw spring-boot:run
   ```

5. Confirm everything registered: open **http://localhost:8761** (Eureka) — you should see all 6 registering
   applications (`API-GATEWAY`, `CUSTOMERS-SERVICE`, `POLICIES-SERVICE`, `AGENTS-SERVICE`, `CLAIMS-SERVICE`,
   `GENAI-SERVICE`) plus `ADMIN-SERVER`. It can take up to ~30 seconds after a service starts for it to
   appear, and up to another ~30 seconds for the gateway to learn about it.

Stopping: `Ctrl+C` in each terminal. In-memory data is lost on stop (see §12).

## 5. Option B — Run with Docker Compose

Runs the whole stack (all 9 services + Zipkin + Prometheus + Grafana) as containers with one command.

1. Make sure Docker Desktop is running:
   ```bash
   docker info
   ```

2. Build the jars (Dockerfiles just `COPY target/*.jar` — they don't run Maven themselves):
   ```bash
   ./mvnw clean package -DskipTests
   ```

3. (Optional) Export a real OpenAI key if you want working chat responses:
   ```bash
   export OPENAI_API_KEY=sk-...        # macOS/Linux
   $env:OPENAI_API_KEY = "sk-..."      # Windows PowerShell
   ```

4. Build the images and start the stack:
   ```bash
   docker compose build
   docker compose up -d
   ```
   The first run also pulls base images (`eclipse-temurin:17-jre-alpine`, `grafana/grafana`,
   `openzipkin/zipkin`, `prom/prometheus`) — expect this to take a few minutes on a clean machine.
   Subsequent rebuilds are fast since those layers are cached.

5. Watch startup, or check status:
   ```bash
   docker compose logs -f              # all services
   docker compose logs -f claims-service   # one service
   docker compose ps -a                 # container status
   ```
   Give the stack roughly 30–60 seconds after `docker compose ps` shows everything `Up` before hitting it
   through the gateway — see the note on Eureka propagation in §10.

To rebuild and restart just one service after a code change:
```bash
./mvnw -pl claims-service package -DskipTests
docker compose build claims-service
docker compose up -d claims-service
```

## 6. Verifying the stack is healthy

| URL | What you should see |
|---|---|
| http://localhost:8080 | **Car Insurance Portal** — the web application's home page (see §7) |
| http://localhost:8761 | Eureka dashboard listing all registered instances |
| http://localhost:9090 | Spring Boot Admin — a tile per registered service, all green |
| http://localhost:8080/actuator/health | `{"status":"UP"}` from the gateway |
| http://localhost:8081/actuator/health ... 8085 | `{"status":"UP", ...}` from each domain service directly |

Every domain service also exposes `GET /actuator/health` with details on its DB connection, Eureka
registration, and (for `claims-service`) circuit breaker state.

## 7. Using the web application

Once the gateway is up (Option A or Option B), the easiest way to exercise the system is the built-in web
portal — no separate frontend process or build step required, since `api-gateway` serves it as static
content alongside its own routing.

**Open http://localhost:8080 in a browser.**

| Page | URL | What it does |
|---|---|---|
| Home | `/` (`index.html`) | Landing page with tiles linking to each section, plus footer links out to Eureka, Admin Server, Grafana, Zipkin, and the gateway's own health endpoint |
| Customers | `/customers.html` | Look up/list policyholders, register a new one, click into a policyholder to see `/customer-detail.html` — their profile and vehicles (add a vehicle from there) |
| Policies | `/policies.html` | Search a customer's policies, issue a new policy, update policy status |
| Agents | `/agents.html` | Browse licensed agents by state or product line, add a new agent |
| Claims | `/claims.html` | File a claim, track status/payout, view the claim timeline |
| Assistant | `/assistant.html` | Chat with the GenAI assistant, optionally scoped to a specific customer (requires `OPENAI_API_KEY` — see §3.1) |

All pages are plain HTML/CSS/JS (`api-gateway/src/main/resources/static/`, entry point `js/api.js`) that
call the same `/api/customers/**`, `/api/policies/**`, `/api/agents/**`, `/api/claims/**`, `/api/genai/**`
routes documented in §8 — the portal is a thin client over the REST API, not a separate service, so
§10's startup-timing and circuit-breaker fallback behavior applies to it too (a page will show a fetch
error instead of data if the backing service isn't registered yet).

There's no live-reload/build step: edit a file under `static/`, rebuild `api-gateway`
(`./mvnw -pl api-gateway package -DskipTests`), and restart it (or `docker compose build api-gateway &&
docker compose up -d api-gateway`) to see changes.

## 8. Trying it end to end via the API

All calls below go through the gateway on port 8080 (`api-gateway` strips the `/api/<service>` prefix
before forwarding). Run them in order — later steps reuse the IDs returned by earlier ones.

```bash
# 1. Create a policyholder
curl -X POST http://localhost:8080/api/customers/policyholders \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jordan","lastName":"Lee","email":"jordan@example.com","state":"TX"}'
# → note the returned "id" (call it PH_ID)

# 2. Add a vehicle to that policyholder
curl -X POST http://localhost:8080/api/customers/policyholders/PH_ID/vehicles \
  -H "Content-Type: application/json" \
  -d '{"vin":"1FTFW1ET1EFA12345","make":"Ford","model":"F-150","year":2020}'
# → note the returned "id" (call it VEH_ID)

# 3. Issue a policy for that policyholder + vehicle
curl -X POST http://localhost:8080/api/policies/policies \
  -H "Content-Type: application/json" \
  -d '{"policyHolderId":PH_ID,"vehicleId":VEH_ID,"coverageType":"FULL","premiumAmount":110.00,"deductible":500.00,"effectiveDate":"2026-01-01","expirationDate":"2026-12-31"}'
# → note the returned "id" (call it POL_ID)

# 4. File a claim (claims-service calls policies-service via Feign to validate the policy)
curl -X POST http://localhost:8080/api/claims/claims \
  -H "Content-Type: application/json" \
  -d '{"policyId":POL_ID,"policyHolderId":PH_ID,"vehicleId":VEH_ID,"incidentDate":"2026-07-01","description":"Hail damage"}'
# → note the returned "id" (call it CLAIM_ID)

# 5. Check the claim's status/timeline
curl http://localhost:8080/api/claims/claims/CLAIM_ID/timeline

# 6. List insurance agents
curl http://localhost:8080/api/agents/agents

# 7. Ask the AI assistant about the policyholder (requires a real OPENAI_API_KEY to get an actual answer;
#    otherwise returns a clean 502 explaining the key is missing)
curl -X POST http://localhost:8080/api/genai/chat/policyholders/PH_ID \
  -H "Content-Type: application/json" \
  -d '{"message":"What does my policy cover and do I have any open claims?"}'
```

Substitute the actual numeric IDs for `PH_ID`, `VEH_ID`, `POL_ID`, `CLAIM_ID` as you go.

Pre-seeded data also exists on first startup (before you create anything): 2 policyholders, 2 vehicles,
2 policies, 1 claim, 2 agents — e.g. `GET /api/customers/policyholders/1` works immediately.

## 9. Observability

| Tool | URL | Notes |
|---|---|---|
| Zipkin | http://localhost:9411 | Distributed traces across all 6 traced services. Search by service name. |
| Prometheus | http://localhost:9091 | Scrapes `/actuator/prometheus` from `api-gateway` + all 5 domain services every 15s. |
| Grafana | http://localhost:3030 | Login `admin` / `admin` (set via `GF_SECURITY_ADMIN_PASSWORD`). Prometheus datasource is pre-provisioned. |
| Spring Boot Admin | http://localhost:9090 | Per-instance health, metrics, env, loggers. |

To watch `claims-service`'s circuit breakers trip and recover (e.g. after stopping `policies-service`):
```bash
curl http://localhost:8084/actuator/circuitbreakers
curl http://localhost:8084/actuator/circuitbreakerevents
```

## 10. A note on startup timing (not a bug)

Service discovery is eventually consistent. Right after starting or restarting a service:
- It can take up to ~30 seconds for a newly-started service to register with Eureka.
- It can take another ~30 seconds for `api-gateway` (and other services) to learn about it, since Eureka
  clients cache the registry and refresh periodically.
- During that window, calls through the gateway to a just-(re)started service may return
  `503 A downstream car insurance service is temporarily unavailable` from the gateway's circuit-breaker
  fallback. This is the resilience mechanism working as intended, not an error — retry after ~30–60 seconds.
- Once a gateway circuit breaker trips open, it stays open for its configured wait duration (60 seconds by
  default) before allowing a trial request through again, even if the downstream service recovers sooner.

## 11. Switching to MySQL (optional)

By default every domain service uses in-memory HSQLDB (data resets on every restart). To use a persistent
MySQL database instead:

1. Start a MySQL instance yourself (not provisioned by `docker-compose.yml`) and create one database per
   service you want on MySQL, e.g. `customers-db`, `policies-db`, `agents-db`, `claims-db`.
2. Run the service(s) with the `mysql` profile active and matching credentials, e.g.:
   ```bash
   SPRING_PROFILES_ACTIVE=mysql MYSQL_HOST=localhost MYSQL_USER=root MYSQL_PASSWORD=root \
     ./mvnw -pl customers-service spring-boot:run
   ```
   Or in Docker Compose, add `SPRING_PROFILES_ACTIVE=mysql` plus the `MYSQL_*` variables to that service's
   `environment:` block and point `MYSQL_HOST` at your MySQL container/host.

Under the `mysql` profile, schema is created/updated via `ddl-auto: update` and the seed `data.sql` files
are **not** applied (`spring.sql.init.mode: never`) — you'll start with an empty schema.

## 12. Stopping and cleaning up

**Local Maven processes:** `Ctrl+C` in each terminal.

**Docker Compose:**
```bash
docker compose stop          # stop containers, keep them (and their state) for a quick restart
docker compose up -d         # resume

docker compose down          # stop and remove containers + the network (images are kept)
docker compose down --rmi local   # also remove the car-insurance/* images this project built
```

All service data is in-memory HSQLDB regardless of local vs. Docker — stopping a service (or its
container) discards its data. Restarting reseeds from each service's `data.sql`.

## 13. Troubleshooting

| Symptom | Likely cause / fix |
|---|---|
| `docker compose up` fails immediately | Docker Desktop isn't running — check `docker info`. |
| A service container exits right after starting | Check its logs: `docker compose logs <service>`. If it mentions `config-server` connection errors, it's almost certainly still starting up — Compose's `depends_on` only waits for the *container* to start, not the app inside it to be ready; the `optional:` config import means it should recover on its own, but very slow machines may need a manual `docker compose up -d <service>` retry. |
| Port already in use | Something else on your machine is using one of 8080–8085, 8761, 8888, 9090, 9091, 9411, or 3030. Stop that process or change the `ports:` mapping in `docker-compose.yml`. |
| `GET /api/.../...` via the gateway returns `503 A downstream car insurance service is temporarily unavailable` | See §10 — wait ~30–60 seconds after startup/restart and retry. If it persists longer, check that the target service is actually `Up` and registered in Eureka (§6). |
| `/api/genai/chat/...` returns `502` with "AI model is unavailable" | Expected without a real `OPENAI_API_KEY` — see §3.1 and §8. |
| Data you created earlier is gone | Expected — HSQLDB is in-memory and resets on every service restart (§12). Use the `mysql` profile (§11) if you need persistence. |
| Maven build fails resolving `spring-ai-*` or Spring Milestone artifacts | Requires internet access to `repo.spring.io/milestone` (declared in the parent `pom.xml`) in addition to Maven Central — corporate proxies/firewalls sometimes block it. |
| Web portal at `http://localhost:8080` loads but pages show fetch errors / spinners that never resolve | The gateway is up but the backing domain service isn't registered in Eureka yet, or its circuit breaker is open — same root cause as the `503` row above. Open the browser console/Network tab to see which `/api/...` call is failing, then check that service's status (§6). |
| Visiting `http://localhost:8081`–`8085` directly instead of through the gateway shows a 404 for portal pages | Expected — the static portal is only served by `api-gateway` (port 8080). The domain services expose only their REST APIs and `/actuator/**`, no HTML. |
