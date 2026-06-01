-- nexus-postgres init script
-- Creates schemas for each service's relational data

CREATE EXTENSION IF NOT EXISTS pgvector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Auth service database
CREATE DATABASE nexus_auth;
-- Journal service database
CREATE DATABASE nexus_journal;
-- CRM service database
CREATE DATABASE nexus_crm;
-- Analytics service database
CREATE DATABASE nexus_analytics;
-- Spring Batch metadata (analytics service uses this)
CREATE DATABASE nexus_batch;
