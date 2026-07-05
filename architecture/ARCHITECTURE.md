# System Architecture

This document describes the intended system architecture for OpenSource Radar AI.
Implementation happens incrementally across phases; this document describes the target
shape so every phase builds toward the same design.

## 1. System Context

```mermaid
flowchart LR
    Dev[Developer]
    FE[Frontend<br/>Next.js Web App]
    BE[Backend API<br/>Spring Boot]
    DB[(PostgreSQL)]
    GH[GitHub API]
    ALG[Algora]
    POL[Polar.sh]
    IH[IssueHunt]
    AI[AI Recommendation Engine]

    Dev -->|browses opportunities| FE
    FE -->|REST / JWT| BE
    BE --> DB
    BE -->|scheduled ingestion| GH
    BE -->|scheduled ingestion| ALG
    BE -->|scheduled ingestion| POL
    BE -->|scheduled ingestion| IH
    BE -->|analyze opportunity| AI
    AI -->|recommendation + score| BE
```

Developers use the frontend to browse opportunities. The backend periodically ingests data
from external OSS sources, persists normalized "opportunities" in PostgreSQL, sends each
opportunity through the AI recommendation engine, and exposes the results through a REST API
secured with JWT.

## 2. Backend: Clean Architecture Layering

The backend follows Clean Architecture (a.k.a. hexagonal architecture). Dependencies always
point **inward** — outer layers depend on inner layers, never the reverse. This keeps
business rules independent of frameworks, databases, and external services, which makes the
core logic testable in isolation and swappable at the edges (e.g., replacing PostgreSQL or
a specific OSS source integration should never require touching business rules).

```mermaid
flowchart TD
    subgraph Interfaces["Interfaces (REST controllers, DTOs)"]
    end
    subgraph Application["Application (use cases, ports)"]
    end
    subgraph Domain["Domain (entities, business rules)"]
    end
    subgraph Infrastructure["Infrastructure (JPA repos, external API clients, config)"]
    end

    Interfaces --> Application
    Infrastructure --> Application
    Application --> Domain
```

- **Domain** — Framework-free business entities and rules (e.g., what makes an "opportunity"
  worth recommending). No Spring, no JPA, no HTTP.
- **Application** — Use cases that orchestrate domain logic, expressed against **ports**
  (interfaces) rather than concrete infrastructure.
- **Infrastructure** — Adapters that implement application ports: JPA repositories, GitHub /
  Algora / Polar.sh / IssueHunt API clients, the AI engine client, Spring configuration.
- **Interfaces** — Inbound adapters: REST controllers and DTOs that translate HTTP requests
  into application use-case calls.

This layering will be introduced with actual code starting in the phase where domain
modeling begins — it is documented here so every subsequent phase is built against the same
target structure rather than improvised ad hoc.

## 3. Frontend

Next.js (App Router) with TypeScript, Tailwind CSS, and shadcn/ui for the component layer.
The frontend consumes the backend's REST API and is responsible only for presentation and
user interaction — no business logic lives in the frontend.

## 4. Cross-Cutting Concerns

| Concern         | Approach                                                         |
|------------------|------------------------------------------------------------------|
| AuthN/AuthZ      | Spring Security + JWT                                            |
| Data ingestion   | Spring Scheduler-driven jobs per external source                 |
| Migrations       | Flyway (versioned SQL migrations, no `ddl-auto: update`)          |
| Local infra      | Docker Compose (PostgreSQL; more services added as needed)        |

## 5. Related Documents

- [docs/adr/](../docs/adr) — Architecture Decision Records explaining *why* each major
  technical choice was made.
