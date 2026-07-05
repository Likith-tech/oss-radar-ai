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

## 5. Data Flow

End-to-end path from an external platform to a recommendation the user sees, spanning the
`crawler`/`github` (ingestion), `entity`/`repository` (persistence), and the AI recommendation
engine boundaries introduced in `architecture/ARCHITECTURE.md` §2.

```mermaid
flowchart LR
    SCHED[Scheduler]
    CRAWL[CrawlerService]
    GH[GitHub API]
    ALG[Algora / Polar.sh / IssueHunt]
    NORM[Normalize into Issue / Bounty / JobOpportunity]
    OPP[(Opportunity)]
    AI[AI Recommendation Engine]
    SCORE[(OpportunityScore)]
    API[REST API]
    NOTIF[NotificationService]
    USER[User]

    SCHED --> CRAWL
    CRAWL --> GH
    CRAWL --> ALG
    GH --> NORM
    ALG --> NORM
    NORM --> OPP
    OPP --> AI
    AI --> SCORE
    SCORE --> OPP
    OPP --> API
    API --> USER
    OPP --> NOTIF
    NOTIF --> USER
```

## 6. Scheduler Flow

`SchedulingConfig` (`@EnableScheduling`) drives jobs defined in the `scheduler` package. Each
run asks every active `Source` to crawl, independent of the others, so one platform's outage
doesn't block ingestion from the rest.

```mermaid
flowchart TD
    TRIGGER["@Scheduled trigger"]
    JOB[Scheduler job]
    CRAWLER_SVC[CrawlerService.crawlAllActiveSources]
    SRC_REPO[SourceRepository: find active sources]
    LOOP{For each active Source}
    CRAWL_SRC[CrawlerService.crawlSource]
    PERSIST[OpportunityService: upsert Opportunity]
    DONE[Run complete]

    TRIGGER --> JOB
    JOB --> CRAWLER_SVC
    CRAWLER_SVC --> SRC_REPO
    SRC_REPO --> LOOP
    LOOP -->|source| CRAWL_SRC
    CRAWL_SRC --> PERSIST
    PERSIST --> LOOP
    LOOP -->|done| DONE
```

## 7. GitHub Integration Flow

Two distinct flows share the `github` package: linking a user's GitHub account (OAuth) and
the scheduled ingestion calls that read public repository/issue data.

```mermaid
sequenceDiagram
    participant U as User
    participant API as REST API
    participant GHS as GithubService
    participant GH as GitHub OAuth/API
    participant DB as GithubAccount (DB)

    U->>API: Connect GitHub account
    API->>GH: Redirect for OAuth consent
    GH-->>API: Authorization code
    API->>GHS: connectAccount(userId, code)
    GHS->>GH: Exchange code for access token
    GH-->>GHS: Access token
    GHS->>DB: Save encrypted token + profile
    GHS-->>U: Account connected

    Note over GHS,GH: Later, on each scheduled crawl
    GHS->>GH: Fetch repositories / issues
    alt GitHub API failure (rate limit, network)
        GH-->>GHS: Error response
        GHS->>GHS: throw GithubApiException
    else success
        GH-->>GHS: Repository / issue payloads
    end
```

## 8. Related Documents

- [docs/adr/](../docs/adr) — Architecture Decision Records explaining *why* each major
  technical choice was made.
