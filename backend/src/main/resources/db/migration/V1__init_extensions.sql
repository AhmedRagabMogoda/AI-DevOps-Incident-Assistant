-- Phase 1: baseline migration.
-- Enables pgcrypto so later migrations (Phase 2+) can use gen_random_uuid()
-- as the default for every entity's UUID primary key.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";
