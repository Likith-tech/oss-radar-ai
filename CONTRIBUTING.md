# Contributing to OpenSource Radar AI

## Local Setup

See [README.md](README.md#local-development-setup) for prerequisites and how to run the
backend, frontend, and local PostgreSQL via Docker Compose.

## Architecture

Read [architecture/ARCHITECTURE.md](architecture/ARCHITECTURE.md) before making structural
changes, and check [docs/adr/](docs/adr) for the reasoning behind existing decisions. If your
change contradicts an existing ADR, open a new ADR proposing the change rather than silently
diverging from it.

## Coding Standards (Backend)

- **Clean Architecture layering** — controllers depend on services, services depend on
  repositories/mappers, never the reverse. Business rules do not leak into controllers.
- **Constructor injection only** — no field injection (`@Autowired` on fields).
- **Entities never cross the API boundary** — every REST endpoint accepts/returns DTOs
  (`Create`/`Update`/`Response`), mapped via MapStruct in the `mapper` package.
- **No `ddl-auto: update`** — all schema changes are Flyway migrations under
  `backend/src/main/resources/db/migration`, named `V{n}__description.sql`.
- **Bean Validation at the boundary** — validate incoming DTOs with `jakarta.validation`
  annotations; let `GlobalExceptionHandler` translate violations into `ErrorResponse`.
- Keep classes small and single-purpose; prefer composing small services over one large one.

## Code Quality Gates

Before opening a PR, run:

```bash
cd backend
./mvnw spotless:apply   # auto-format to the project's Google Java Format style
./mvnw verify            # compiles, runs tests, and runs Checkstyle/PMD/JaCoCo
```

Checkstyle and PMD currently report violations without failing the build (`failOnViolation:
false`) while the codebase catches up to the full rule set — please still address violations
you introduce rather than relying on that leniency.

## Commit Messages

Use [Conventional Commits](https://www.conventionalcommits.org/)-style prefixes:

```
feat: add PostgreSQL and Docker Compose configuration
fix: correct Flyway baseline setting for local profile
docs: document GitHub label taxonomy
chore: add Spotless and Checkstyle to the build
```

Keep commits scoped to one logical change — avoid bundling unrelated changes into a single
commit.

## Pull Requests

- Fill out the PR template completely, including the test plan.
- Keep PRs focused; large, unrelated changes are harder to review and revert.
- A [CODEOWNERS](.github/CODEOWNERS) reviewer is requested automatically.
- Reference the label taxonomy in [docs/GITHUB_LABELS.md](docs/GITHUB_LABELS.md) when triaging
  issues you open or pick up.

## Reporting Bugs / Requesting Features

Use the issue templates under `.github/ISSUE_TEMPLATE/` — they prompt for the information
needed to triage quickly (reproduction steps, environment, problem statement).
