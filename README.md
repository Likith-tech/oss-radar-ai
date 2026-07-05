# OpenSource Radar AI

OpenSource Radar AI is a platform that helps developers discover meaningful open-source
opportunities — bounties, good-first-issues, help-wanted issues, companies hiring OSS
contributors, and trending projects — and uses AI to recommend whether a given opportunity
is worth attempting.

> **Status:** Phase 3 — Backend architecture skeleton (domain model, DTOs, repository/service
> contracts, mappers, and cross-cutting configuration). No business logic has been implemented
> yet — service interfaces have no implementations.

## Data Sources (planned)

- GitHub API
- Algora
- Polar.sh
- IssueHunt
- Other OSS discovery sources

## Tech Stack

| Layer      | Technology                                                        |
|------------|--------------------------------------------------------------------|
| Backend    | Java 21, Spring Boot 3, Spring Security, JWT, Spring Data JPA, Flyway, MapStruct, springdoc-openapi, Maven |
| Frontend   | Next.js, TypeScript, Tailwind CSS, shadcn/ui                       |
| Database   | PostgreSQL                                                          |
| Deployment | Docker, Docker Compose                                              |

## Repository Layout

```
OpenSourceRadarAI/
├── architecture/    High-level system architecture and diagrams
├── docs/             ADRs, API references, and other supporting documentation
├── backend/          Spring Boot 3 (Java 21) REST API
├── frontend/         Next.js (TypeScript) web application
├── docker/           Docker Compose definitions for local infrastructure
└── .vscode/          Shared editor settings (JDK path, formatting)
```

See [architecture/ARCHITECTURE.md](architecture/ARCHITECTURE.md) for the system design and
[docs/adr/](docs/adr) for the reasoning behind key technical decisions.

## Prerequisites

- JDK 21 (Eclipse Temurin recommended)
- Node.js 20+ and npm
- Docker Desktop (for local PostgreSQL)
- Git

## Local Development Setup

### 1. Start local infrastructure (PostgreSQL)

```bash
cd docker
cp .env.example .env   # adjust credentials if needed
docker compose up -d
```

Optionally start pgAdmin too: `docker compose --profile tools up -d`.

### 2. Run the backend

```bash
cd backend
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`, health at
`http://localhost:8080/actuator/health`, and Swagger UI at
`http://localhost:8080/swagger-ui.html`.

### 3. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The web app will be available at `http://localhost:3000`.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for local setup, coding standards, and how to submit
changes.

## Project Status

This repository is being built incrementally, phase by phase, following Clean Architecture
and SOLID principles. Current phase: **Phase 3 — Backend Architecture Skeleton** (domain
entities, DTOs, repository/service contracts, mappers, and configuration; no service
implementations or controllers yet).
