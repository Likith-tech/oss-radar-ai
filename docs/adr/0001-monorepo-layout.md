# 0001 — Use a Single Monorepo for Backend, Frontend, and Infra

## Status
Accepted

## Context
The platform consists of a Spring Boot backend, a Next.js frontend, and Docker-based local
infrastructure. These pieces version together at this stage of the project — there is no
independent release cadence per component yet, and a single contributor (or small team) needs
to reason about the whole system at once.

## Decision
Keep `backend/`, `frontend/`, `docker/`, `architecture/`, and `docs/` as top-level folders in
one Git repository, rather than splitting into separate repositories per component.

## Consequences
- Single source of truth for architecture docs, ADRs, and cross-cutting changes (e.g., an API
  contract change touches both `backend/` and `frontend/` in one commit/PR).
- CI/CD pipelines will need path-based triggers later so backend and frontend build/deploy
  independently despite sharing a repo.
- If the project grows to the point where backend and frontend have independent teams and
  release cadences, this decision should be revisited and superseded.
