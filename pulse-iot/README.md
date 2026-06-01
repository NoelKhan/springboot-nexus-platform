# PULSE — Reactive IoT Operations Platform

> **Option B** — choose this if your team wants to go deep on reactive programming, IoT, and streaming before adding CRM/journaling concerns.

## What It Does

PULSE is an IoT-first smart environment monitoring platform with AI-powered anomaly detection and a lightweight operations CRM. Think "smart building operations dashboard + field crew CRM + anomaly alerting".

## Domain: Smart Building / Home Automation

- **Sensor Network**: Temperature, CO₂, air quality, motion, energy meters across rooms/zones
- **Anomaly Detection**: ML model (trained with Spring AI embeddings) flags unusual readings
- **Operations CRM**: Manage technicians, maintenance tickets, facility contacts
- **Live Dashboard**: Fully reactive — no polling, only push

## Architecture

```
IoT Devices (MQTT) ──► Kafka ──► PULSE Core (WebFlux) ──► TimescaleDB (time-series)
                                       │                    └── Redis (live cache)
                                       │
                              AI Anomaly Service ──► WebSocket alerts ──► Frontend
                                       │
                              Operations CRM ──► PostgreSQL
```

## Why PULSE Teaches Different Things Than NEXUS

| Concern | NEXUS | PULSE |
|---------|-------|-------|
| Programming model | Mixed MVC + reactive | Pure reactive (WebFlux throughout) |
| Database | Multi-DB (JPA + Mongo + Elastic) | TimescaleDB + R2DBC (pure reactive) |
| AI | Journal insights, RAG | Anomaly detection, time-series forecasting |
| Frontend | Full SPA | Real-time dashboard (charts, WebSocket) |
| Team complexity | High (10 services) | Medium (5 services) |

## Tech Stack

```
Backend:      Spring WebFlux (reactive, non-blocking throughout)
DB:           TimescaleDB (PostgreSQL with time-series hypertables) via R2DBC
Cache:        Redis Reactive (Lettuce)
Messaging:    Apache Kafka (high-throughput sensor stream)
AI:           Spring AI + time-series anomaly detection
WebSocket:    Spring WebSocket (reactive) for live alerts
Container:    Docker Compose
Monitoring:   Prometheus + Grafana (IoT-specific dashboards)
```

## Team Breakdown (4 people)

- **P1**: Sensor ingestion service (Kafka consumer, R2DBC persistence, data validation)
- **P2**: AI anomaly detection (Spring AI, embedding-based outlier detection, alerting)
- **P3**: Operations CRM + reactive APIs (contacts, tickets, schedules)
- **P4**: Reactive gateway + frontend (WebFlux gateway, real-time Angular/React dashboard)

## Key Spring Features Covered

- Spring WebFlux (Flux/Mono throughout, no blocking)
- Spring Data R2DBC (reactive relational)
- Spring Data Redis Reactive (ReactiveRedisTemplate)
- Spring Kafka (reactive Kafka with reactor-kafka)
- Spring AI (anomaly detection, embeddings)
- Spring WebSocket (reactive SSE + STOMP)
- Micrometer (IoT-specific metrics)
- Spring Cloud Gateway (reactive)

## Module Structure

```
pulse-platform/
├── pulse-gateway/          # Reactive API Gateway (Spring Cloud Gateway)
├── pulse-sensor-ingest/    # High-throughput sensor data ingestion
├── pulse-anomaly/          # AI-powered anomaly detection
├── pulse-ops-crm/          # Operations CRM (R2DBC)
└── pulse-dashboard/        # Angular/React real-time dashboard
```

## Starter: pulse-sensor-ingest

The `pulse-sensor-ingest` module in this directory is a runnable Spring WebFlux + Kafka + R2DBC starter you can extend.
