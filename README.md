# Nexus Platform — AI-Powered Life & Work Intelligence Suite

> A Spring Boot microservices showcase covering **most major Spring modules** through a practical, team-buildable application that merges **AI insights**, **IoT data**, **CRM workflows**, and **personal productivity** (journaling, notes) into a single platform.

---

## Why This Project?

This platform was designed to answer a simple question: _"What if one piece of software handled your work relationships, personal thoughts, physical environment data, and AI insights in one place?"_

The answer is **Nexus** — think Notion + Salesforce CRM + Home Assistant + ChatGPT, but you own every byte of it and the codebase teaches you the full Spring Boot ecosystem.

---

## Status

All ten services below exist and build (`mvn verify` in CI), but this is a skeleton to build on:
there are no automated tests yet, and the checklist at the end marks what isn't wired up.
Two other designs were considered and not built: a reactive IoT platform (PULSE) and a
graph-backed knowledge base (COGNIX).

---

## The Platform

### What It Does

| Module            | Purpose                                                                      | Key Spring Modules                                   |
| ----------------- | ---------------------------------------------------------------------------- | ---------------------------------------------------- |
| `nexus-gateway`   | API Gateway — single entry point, rate limiting, JWT routing                 | Spring Cloud Gateway                                 |
| `nexus-registry`  | Service discovery — all services register here                               | Spring Cloud Netflix Eureka                          |
| `nexus-config`    | Centralised configuration server                                             | Spring Cloud Config                                  |
| `nexus-auth`      | User registration, JWT issuance, OAuth2                                      | Spring Security 6, Spring Data JPA                   |
| `nexus-journal`   | Journal entries (MongoDB) + structured Notes (PostgreSQL) + full-text search | Spring Data MongoDB, JPA, Elasticsearch, Redis Cache |
| `nexus-crm`       | Contacts, deals, pipeline, interactions                                      | Spring Data JPA, Spring Kafka, Spring Cache          |
| `nexus-ai`        | LLM-powered insights, journal summaries, semantic search, CRM enrichment     | Spring AI, PGVector                                  |
| `nexus-iot`       | Ingest sensor readings (MQTT/Kafka), reactive time-series                    | Spring WebFlux, Spring Kafka, R2DBC                  |
| `nexus-notify`    | WebSocket notifications + email delivery                                     | Spring WebSocket, Spring Mail, Spring Kafka          |
| `nexus-analytics` | Scheduled batch analytics, dashboards                                        | Spring Batch, Spring Scheduler                       |

### Architecture Diagram

```
Browser / Mobile
      │
      ▼
┌─────────────────────────────┐
│      nexus-gateway :8080    │  ◄── JWT validation, rate limiting, routing
│   Spring Cloud Gateway      │
└────────────┬────────────────┘
             │ Eureka Service Discovery
┌────────────▼────────────────────────────────────────────────┐
│                      nexus-registry :8761                   │
│                  Spring Cloud Netflix Eureka                │
└─────────────────────────────────────────────────────────────┘
      │         │         │          │        │        │
      ▼         ▼         ▼          ▼        ▼        ▼
  :8081     :8082      :8083       :8084   :8085    :8086    :8087
  auth    journal      crm         ai      iot    notify  analytics
  ─────   ───────      ───         ──      ───    ──────  ─────────
  JPA     JPA+Mongo   JPA+Kafka  SpringAI WebFlux WebSocket Batch
  Redis   Elastic     Redis      PGVector Kafka   Mail    Scheduler
  BCrypt  Redis                  Redis    R2DBC
```

### Data Persistence Matrix

| Service   | PostgreSQL       | MongoDB         | Redis           | Elasticsearch    | Kafka          | PGVector   |
| --------- | ---------------- | --------------- | --------------- | ---------------- | -------------- | ---------- |
| auth      | users, sessions  | —               | token blacklist | —                | —              | —          |
| journal   | notes, notebooks | journal entries | entry cache     | full-text search | —              | —          |
| crm       | contacts, deals  | —               | contact cache   | —                | deal events    | —          |
| ai        | —                | —               | prompt cache    | —                | insight events | embeddings |
| iot       | —                | —               | live readings   | —                | sensor stream  | —          |
| notify    | notification log | —               | pub/sub         | —                | triggers       | —          |
| analytics | aggregations     | —               | summary cache   | —                | —              | —          |

---

## Team Division (4 people)

### Person 1 — Backend Core

**Owns:** `nexus-auth`, `nexus-journal`, `nexus-config`, `nexus-registry`

- Spring Security 6, JWT, OAuth2
- Spring Data JPA (PostgreSQL)
- Spring Data MongoDB
- Spring Cache + Redis
- Spring Cloud Config

### Person 2 — AI & Integration Engineer

**Owns:** `nexus-ai`, `nexus-iot`, Kafka configuration

- Spring AI (ChatClient, VectorStore)
- Spring WebFlux (reactive streams)
- Spring Kafka (producers/consumers)
- Spring Data R2DBC
- PGVector for semantic search

### Person 3 — Business Logic & APIs

**Owns:** `nexus-crm`, `nexus-analytics`, `nexus-notify`

- Spring Data JPA (complex queries, JPQL)
- Spring Batch (scheduled jobs)
- Spring WebSocket (STOMP)
- Spring Mail (Thymeleaf templates)
- Domain modelling (DDD patterns)

### Person 4 — Infrastructure & Frontend

**Owns:** `nexus-gateway`, Docker, CI/CD, Angular/React frontend

- Spring Cloud Gateway (filters, predicates)
- Micrometer + Prometheus + Grafana
- Docker Compose, Kubernetes manifests
- Angular or React frontend
- GitHub Actions CI/CD

---

## Full Tech Stack

### Backend

| Layer             | Technology                                                                      |
| ----------------- | ------------------------------------------------------------------------------- |
| Framework         | Spring Boot 3.3.4                                                               |
| Service Discovery | Spring Cloud Netflix Eureka                                                     |
| API Gateway       | Spring Cloud Gateway                                                            |
| Config            | Spring Cloud Config                                                             |
| Security          | Spring Security 6 + JWT (JJWT 0.12)                                             |
| ORM               | Spring Data JPA (Hibernate 6)                                                   |
| Document DB       | Spring Data MongoDB                                                             |
| Cache             | Spring Data Redis (Lettuce)                                                     |
| Search            | Spring Data Elasticsearch                                                       |
| Reactive          | Spring WebFlux + Project Reactor                                                |
| Reactive DB       | Spring Data R2DBC                                                               |
| Messaging         | Spring Kafka                                                                    |
| AI                | Spring AI 1.0 (OpenAI / Ollama)                                                 |
| Vector DB         | PGVector (via Spring AI)                                                        |
| Batch             | Spring Batch 5                                                                  |
| Scheduling        | Spring Scheduler                                                                |
| WebSocket         | Spring WebSocket + STOMP                                                        |
| Email             | Spring Mail + Thymeleaf                                                         |
| Monitoring        | Micrometer + Actuator + Prometheus                                              |
| Tracing           | Micrometer Tracing + Zipkin                                                     |
| Testing           | Spring Boot Test, Testcontainers, MockMvc (dependencies in place, no tests yet) |
| Build             | Maven (multi-module)                                                            |
| Language          | Java 21 (records, sealed classes, virtual threads)                              |

### Infrastructure

| Component     | Technology                        |
| ------------- | --------------------------------- |
| Databases     | PostgreSQL 16, MongoDB 7, Redis 7 |
| Search        | Elasticsearch 8                   |
| Messaging     | Apache Kafka 3.7 + Zookeeper      |
| AI Backend    | OpenAI API or Ollama (local LLM)  |
| Vector DB     | PGVector (PostgreSQL extension)   |
| Tracing       | Zipkin                            |
| Metrics       | Prometheus + Grafana              |
| Container     | Docker + Docker Compose           |
| Orchestration | Kubernetes (production)           |

### Frontend (Optional, assigned to Person 4)

- Angular 18 or React 18 + TypeScript
- WebSocket client (STOMP.js / SockJS)
- Chart.js for analytics dashboards

---

## Getting Started

### Prerequisites

- Java 21
- Docker & Docker Compose
- Maven 3.9+

### Start Infrastructure

```bash
cd springboot-nexus-platform
make infra-up       # starts PostgreSQL, MongoDB, Redis, Kafka, Elasticsearch, Zipkin
```

### Build All Services

```bash
make build          # mvn clean package -DskipTests
```

### Start Services (development)

```bash
make dev            # starts config → registry → gateway → all services
```

### Run Tests

```bash
make test           # mvn test (no tests yet)
```

---

## Spring Boot Features Coverage Checklist

Ticked items are used in the code; the rest are planned.

- [x] Spring Web (REST APIs, content negotiation)
- [x] Spring WebFlux (reactive REST, SSE)
- [x] Spring Security 6 (filter chain, JWT, RBAC)
- [x] Spring Data JPA (repositories, JPQL, projections, auditing)
- [x] Spring Data MongoDB (documents, text search, aggregations)
- [x] Spring Data Redis (value ops, hash ops, pub/sub, session)
- [ ] Spring Data Elasticsearch (full-text search, highlight)
- [x] Spring Data R2DBC (reactive relational)
- [x] Spring Cache (@Cacheable, @CacheEvict, @CachePut)
- [x] Spring Kafka (producers, consumers, DLQ)
- [x] Spring AI (ChatClient, VectorStore, RAG)
- [x] Spring Batch (jobs, steps, readers, processors, writers)
- [x] Spring Scheduler (@Scheduled, cron expressions)
- [x] Spring WebSocket (STOMP, topic broadcasts)
- [x] Spring Mail (HTML templates with Thymeleaf)
- [x] Spring Cloud Config (centralised configuration)
- [x] Spring Cloud Eureka (service discovery)
- [x] Spring Cloud Gateway (routing, filters, rate limiting)
- [x] Spring Actuator (health, metrics, info endpoints)
- [x] Spring Validation (Bean Validation, custom validators)
- [ ] Spring AOP (logging, performance, audit aspects)
- [ ] Spring Retry (with exponential backoff)
- [ ] Spring Boot Test (integration tests, Testcontainers)
- [x] Micrometer Tracing (distributed traces, Zipkin)
