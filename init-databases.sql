-- Runs once on a fresh Postgres data volume (docker-entrypoint-initdb.d).
-- POSTGRES_DB is already smart_tourism_db, so we are connected to the app database.

-- Dedicated Keycloak database (same Postgres instance, separate catalog).
SELECT 'CREATE DATABASE keycloak_db'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'keycloak_db')\gexec

-- pgvector for Spring AI vector store (optional at runtime; safe if unused).
CREATE EXTENSION IF NOT EXISTS vector;
