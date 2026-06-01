# Team Guide — Nexus Platform

## Quick Start for Each Team Member

### Prerequisites (all team members)
```bash
git clone <repo>
cd springboot-nexus-platform
make infra-up         # starts all Docker infrastructure
mvn clean package -DskipTests  # build all modules
```

---

## Person 1 — Backend Core

### You own:
- `nexus-config` — Config server
- `nexus-registry` — Eureka server  
- `nexus-auth` — User registration, JWT, token blacklist
- `nexus-journal` — Journal entries + Notes (multi-database)

### First week tasks:
1. Start the config server and registry: `make config-start && make registry-start`
2. Verify auth service starts: `cd nexus-auth && mvn spring-boot:run`
3. Test registration: `POST http://localhost:8081/api/auth/register`
4. Add Flyway migrations to `nexus-auth/src/main/resources/db/migration/`
5. Write integration tests using Testcontainers

### Key files to study first:
- [nexus-auth/.../security/SecurityConfig.java](nexus-auth/src/main/java/com/selfmade/nexus/auth/security/SecurityConfig.java)
- [nexus-journal/.../service/JournalService.java](nexus-journal/src/main/java/com/selfmade/nexus/journal/service/JournalService.java)

### Learning goals:
- Spring Security 6 filter chain (no WebSecurityConfigurerAdapter)
- BCrypt password encoding
- Spring Data JPA vs MongoDB — when to use which
- `@Cacheable` / `@CacheEvict` with Redis
- `@Transactional` semantics with multiple data stores

---

## Person 2 — AI & Integration

### You own:
- `nexus-ai` — Spring AI, vector store, LLM insights
- `nexus-iot` — Reactive sensor ingestion (WebFlux + Kafka + R2DBC)
- Kafka topic configuration

### First week tasks:
1. Set up Ollama locally: `make ollama-start && make ollama-pull`
2. Configure `nexus-ai/src/main/resources/application.yml` to use Ollama instead of OpenAI
3. Start IoT service: `cd nexus-iot && mvn spring-boot:run`
4. Test sensor ingestion: `POST http://localhost:8085/api/iot/readings`
5. Test SSE stream: `curl -N http://localhost:8085/api/iot/stream/office`

### Key files to study first:
- [nexus-ai/.../service/InsightService.java](nexus-ai/src/main/java/com/selfmade/nexus/ai/service/InsightService.java)
- [nexus-iot/.../service/IotService.java](nexus-iot/src/main/java/com/selfmade/nexus/iot/service/IotService.java)
- [nexus-iot/.../controller/IotController.java](nexus-iot/src/main/java/com/selfmade/nexus/iot/controller/IotController.java)

### Learning goals:
- Spring AI ChatClient API (prompt composition, system messages)
- VectorStore + similarity search (RAG pattern)
- Spring WebFlux: `Flux<T>` vs `Mono<T>`, reactive operators
- R2DBC vs JDBC — when blocking is a problem
- Reactor Sinks for real-time streaming
- Kafka consumer error handling + manual acknowledgment

---

## Person 3 — Business Logic & Async

### You own:
- `nexus-crm` — Contacts, deals, pipeline (JPA + Kafka events)
- `nexus-notify` — WebSocket notifications + email (Kafka consumer)
- `nexus-analytics` — Spring Batch nightly jobs + analytics APIs

### First week tasks:
1. Start CRM service: `cd nexus-crm && mvn spring-boot:run`
2. Create a contact: `POST http://localhost:8083/api/crm/contacts`
3. Create a deal and move it through stages — watch Kafka events in Kafka UI
4. Set up MailHog for email testing: `docker run -p 1025:1025 -p 8025:8025 mailhog/mailhog`
5. Configure `nexus-notify` to use MailHog, trigger a notification

### Key files to study first:
- [nexus-crm/.../service/CrmService.java](nexus-crm/src/main/java/com/selfmade/nexus/crm/service/CrmService.java) — Kafka event publishing
- [nexus-notify/.../kafka/NotificationConsumer.java](nexus-notify/src/main/java/com/selfmade/nexus/notify/kafka/NotificationConsumer.java)
- [nexus-analytics/.../batch/JournalAnalyticsBatchConfig.java](nexus-analytics/src/main/java/com/selfmade/nexus/analytics/batch/JournalAnalyticsBatchConfig.java)

### Learning goals:
- Spring Kafka producer/consumer + offset management
- Event-driven architecture (publish event → multiple independent consumers)
- Spring WebSocket + STOMP topic/queue routing
- Spring Mail + Thymeleaf HTML email templates
- Spring Batch 5: Job, Step, ItemReader, ItemProcessor, ItemWriter
- `@Scheduled` cron expressions
- `@PreAuthorize` for role-based access control

---

## Person 4 — Infrastructure & Frontend

### You own:
- `nexus-gateway` — API Gateway (routing, JWT validation, rate limiting)
- Docker Compose, CI/CD (`.github/workflows/`)
- Prometheus + Grafana dashboards
- Frontend (Angular or React)

### First week tasks:
1. Start the full gateway: `cd nexus-gateway && mvn spring-boot:run`
2. Verify all routes work through the gateway (`localhost:8080`)
3. Check Kafka UI: `http://localhost:8090`
4. Check Zipkin traces: `http://localhost:9411`
5. Set up Grafana datasource pointing to Prometheus
6. Create a Spring Boot dashboard in Grafana (import dashboard ID 11378)
7. Scaffold the Angular/React frontend

### Key files to study first:
- [nexus-gateway/.../filter/JwtGatewayFilter.java](nexus-gateway/src/main/java/com/selfmade/nexus/gateway/filter/JwtGatewayFilter.java)
- [nexus-gateway/src/main/resources/application.yml](nexus-gateway/src/main/resources/application.yml) — routes + rate limiting

### Learning goals:
- Spring Cloud Gateway: predicates, filters, global filters
- Rate limiting with Redis token bucket
- Circuit breaker with Resilience4j
- Micrometer metrics + Prometheus scraping
- Distributed tracing with Zipkin (B3 propagation)
- Docker multi-stage builds
- GitHub Actions CI matrix (build + test all modules)

---

## End-to-End Flow Example

Here's a full flow that exercises every service:

```
1. Register user       → POST /api/auth/register
                       → nexus-auth creates user in PostgreSQL

2. Login               → POST /api/auth/login  
                       → nexus-auth returns JWT

3. Create journal entry → POST /api/journal/entries (with JWT)
                       → nexus-gateway validates JWT, routes to nexus-journal
                       → nexus-journal saves to MongoDB, caches in Redis

4. Get AI insight       → POST /api/ai/insights/journal/{entryId}
                       → nexus-ai calls OpenAI/Ollama, caches response in Redis
                       → Response cached for 1 hour

5. IoT reading arrives  → Kafka → nexus-iot saves to R2DBC, pushes to SSE stream
                       → Frontend dashboard updates in real-time

6. Create CRM deal     → POST /api/crm/deals
                       → Move through stages: PATCH /api/crm/deals/{id}/stage

7. Deal stage change    → nexus-crm publishes Kafka event
                       → nexus-ai consumes: generates next-action suggestions
                       → nexus-notify consumes: pushes WebSocket notification + email
                       → nexus-analytics tracks pipeline metric change

8. Nightly at 2AM       → nexus-analytics Spring Batch job
                       → Reads all journal entries from MongoDB
                       → Calculates mood trends, saves to PostgreSQL analytics table
```

---

## Service URLs Quick Reference

| Service | URL | Purpose |
|---------|-----|---------|
| API Gateway | http://localhost:8080 | All client traffic goes here |
| Eureka Dashboard | http://localhost:8761 | Service registration status |
| Config Server | http://localhost:8888 | Config endpoint |
| Auth Service | http://localhost:8081 | Direct (bypass gateway in dev) |
| Journal Service | http://localhost:8082 | Direct |
| CRM Service | http://localhost:8083 | Direct |
| AI Service | http://localhost:8084 | Direct |
| IoT Service | http://localhost:8085 | Direct + SSE stream |
| Notify Service | http://localhost:8086 | Direct + WebSocket |
| Analytics | http://localhost:8087 | Direct |
| Kafka UI | http://localhost:8090 | Browse topics and messages |
| Zipkin | http://localhost:9411 | Distributed traces |
| Prometheus | http://localhost:9090 | Metrics |
| Grafana | http://localhost:3001 | Dashboards (admin/nexus_secret) |
| Ollama | http://localhost:11434 | Local LLM |
