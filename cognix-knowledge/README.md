# COGNIX — AI-Enhanced Team Knowledge Base & CRM

> **Option C** — choose this if your team wants to explore graph databases, knowledge management, RAG patterns, and a more sophisticated CRM with relationship intelligence.

## What It Does

COGNIX is a collaborative knowledge management platform where team notes, client relationships, and organizational knowledge are first-class citizens. AI doesn't just summarize — it maps connections between people, topics, and opportunities.

Think: Roam Research + HubSpot CRM + Notion AI, but with a graph database powering the relationship layer.

## Domain: Knowledge-Driven CRM

- **Knowledge Graph**: People, companies, topics, and projects stored as nodes in Neo4j
- **Team Notes**: Collaborative markdown notes with real-time co-editing (Spring WebSocket)
- **Smart CRM**: Contacts enriched with relationship paths ("Alice knows Bob through Project X")
- **AI-Powered Q&A**: Ask questions about your knowledge base — answered via RAG over the graph
- **Document Intelligence**: Upload PDFs/docs, extract entities, add to the knowledge graph

## Architecture

```
Notes/Docs ──► Document Processor ──► Entity Extraction (Spring AI) ──► Neo4j Graph
                                              │                               │
                     Elasticsearch (FTS) ◄───┘                    Relationship Queries
                                              │
                     ChatClient (RAG) ──────────────────────────────► User Q&A
```

## Why COGNIX Teaches Different Things

| Concern | NEXUS | COGNIX |
|---------|-------|-------|
| Database | Relational + Document + KV + Search | Graph (Neo4j) + Relational + Search |
| AI Pattern | Journal insights + semantic search | RAG over knowledge graph |
| Data Model | Entity-centric (users, contacts) | Relationship-centric (graph traversal) |
| Real-time | IoT streaming | Collaborative editing (CRDT patterns) |
| Unique challenge | Multi-DB coordination | Graph query design (Cypher) |

## Tech Stack

```
Backend:       Spring Boot 3.x (MVC)
Graph DB:      Neo4j 5 via Spring Data Neo4j
Relational:    PostgreSQL (user data, billing)
Search:        Elasticsearch (full-text + vector)
Cache:         Redis
Messaging:     Spring Kafka (document processing pipeline)
AI:            Spring AI (OpenAI / Ollama) + PGVector RAG
WebSocket:     STOMP for collaborative editing
File Storage:  MinIO (S3-compatible, local) for document uploads
```

## Key Spring Features Covered

- Spring Data Neo4j (graph entities, @Node, @Relationship, Cypher queries)
- Spring Data Elasticsearch (vector + keyword search)
- Spring AI (entity extraction, RAG pipeline, embeddings)
- Spring WebSocket (collaborative real-time editing)
- Spring Batch (document ingestion pipeline)
- Spring Content (file storage abstraction — MinIO / S3)
- Spring Security (team spaces, permissions per knowledge base)

## Team Breakdown (4 people)

- **P1**: Graph data model + Neo4j (Spring Data Neo4j, Cypher queries, relationship API)
- **P2**: AI pipeline (entity extraction, RAG, PGVector, Spring AI ChatClient)
- **P3**: Notes + CRM APIs (real-time editing, contact management, search)
- **P4**: Frontend + document upload (Angular/React, WebSocket collaborative editor)

## Module Structure

```
cognix-platform/
├── cognix-gateway/          # API Gateway
├── cognix-auth/             # Auth (shared pattern from NEXUS nexus-auth)
├── cognix-graph/            # Neo4j knowledge graph service
├── cognix-ai/               # AI pipeline: extraction + RAG + embeddings
├── cognix-notes/            # Collaborative notes (WebSocket + PostgreSQL)
├── cognix-crm/              # Graph-enriched CRM contacts
└── cognix-search/           # Unified search (Elasticsearch + vector)
```

## Sample Neo4j Data Model

```cypher
// Nodes
(:Person {name, email, role})
(:Company {name, domain, industry})
(:Topic {name, description})
(:Note {title, content, createdAt})
(:Project {name, status})

// Relationships
(:Person)-[:WORKS_AT]->(:Company)
(:Person)-[:KNOWS {since, context}]->(:Person)
(:Note)-[:MENTIONS]->(:Person)
(:Note)-[:TAGGED_WITH]->(:Topic)
(:Project)-[:INVOLVES]->(:Person)
(:Deal)-[:WITH]->(:Company)
```

## Getting Started

This directory contains the skeleton. Use NEXUS as a reference for auth, gateway, and Kafka patterns — they are identical. The unique work in COGNIX is in `cognix-graph` and `cognix-ai`.
