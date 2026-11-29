-- nexus-postgres init script: one database per service that keeps relational data.
-- Runs once, through psql, when the volume is first created.

CREATE DATABASE nexus_auth;
CREATE DATABASE nexus_journal;
CREATE DATABASE nexus_crm;
CREATE DATABASE nexus_ai;
CREATE DATABASE nexus_iot;
CREATE DATABASE nexus_analytics;
-- Spring Batch metadata (analytics service uses this)
CREATE DATABASE nexus_batch;

-- Extensions are per database: the AI service's vector store needs pgvector
-- (whose extension is called "vector").
\connect nexus_ai
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
