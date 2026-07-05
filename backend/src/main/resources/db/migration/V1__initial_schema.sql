-- Enables gen_random_uuid() so future migrations can use UUID primary keys
-- instead of sequential IDs, avoiding resource enumeration on the public API.
CREATE EXTENSION IF NOT EXISTS pgcrypto;
