# 0002 — Backend on Java 21 + Spring Boot 3

## Status
Accepted

## Context
The backend needs to run scheduled ingestion jobs against multiple external APIs, persist
normalized data, expose a secured REST API, and remain maintainable by someone building a
resume-grade, production-quality reference project. It should follow patterns that are
directly recognizable to engineering teams evaluating the code.

## Decision
- **Java 21 (LTS)** — the current long-term-support release; avoids pinning the project to a
  version that loses support before the project is finished, while still giving access to
  modern language features (virtual threads, record patterns, sequenced collections).
- **Spring Boot 3.5.x** — latest stable Spring Boot 3 line, on the Jakarta EE namespace.
- **Spring Data JPA** for persistence, **Flyway** for versioned schema migrations (no
  `ddl-auto: update` in any environment — schema changes are explicit and reviewable).
- **Spring Security + JWT** for stateless authentication, appropriate for a REST API
  consumed by a separate frontend origin.
- **Maven** (with the Maven Wrapper committed) over Gradle, for ubiquity and simpler onboarding
  for reviewers unfamiliar with the project.

## Consequences
- Contributors need JDK 21 installed; this is documented in the root `README.md`.
- All schema changes must ship as Flyway migrations under
  `backend/src/main/resources/db/migration`.
- Business logic must be organized per Clean Architecture (see
  `architecture/ARCHITECTURE.md`) rather than as transaction-script controllers.
