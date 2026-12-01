-- Create dedicated database for Keycloak 26 alongside smart_tourism_db
CREATE DATABASE keycloak_db;

-- Enable pgvector extension inside smart_tourism_db for Spring AI Vector Store
\connect smart_tourism_db;
CREATE EXTENSION IF NOT EXISTS vector;
