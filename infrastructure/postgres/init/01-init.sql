-- Database per service: no service reads another service's tables
CREATE DATABASE account_db;
CREATE DATABASE payment_db;
CREATE DATABASE ledger_db;
CREATE DATABASE fraud_db;

\c fraud_db
CREATE EXTENSION IF NOT EXISTS vector;   -- pgvector, used for fraud embeddings