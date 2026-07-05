# 0004 — Local PostgreSQL via Docker Compose

## Status
Accepted

## Context
Every contributor needs a consistent local PostgreSQL instance without manually installing
and configuring a database server, and the setup should mirror how the database is likely to
be run in production (containerized).

## Decision
Provide `docker/docker-compose.yml` defining a single `postgres` service, configured entirely
through environment variables (`docker/.env`, based on `docker/.env.example`), with a named
volume for data persistence and a healthcheck.

## Consequences
- No database credentials are hardcoded in version control; `docker/.env` is gitignored and
  `docker/.env.example` documents the required variables with safe local-only defaults.
- The backend's `application.yml` datasource URL must stay in sync with the values in
  `docker/.env.example` for local development to work out of the box.
- As the platform grows (e.g., caching, message queues), additional services will be added to
  the same `docker-compose.yml` rather than introducing separate compose files.
