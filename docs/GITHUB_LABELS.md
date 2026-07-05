# GitHub Labels

Standard label set used to triage issues and pull requests. Colors are suggestions to keep
the label list visually scannable in the GitHub UI.

## Type

| Label           | Color     | Meaning                                      |
|-----------------|-----------|-----------------------------------------------|
| `type: bug`     | `#d73a4a` | Something isn't working as expected            |
| `type: feature` | `#a2eeef` | New capability or enhancement                  |
| `type: question`| `#d876e3` | A question, not an actionable change           |
| `type: chore`   | `#cfd3d7` | Tooling, dependencies, build, or CI maintenance |
| `type: docs`    | `#0075ca` | Documentation-only change                      |

## Status

| Label             | Color     | Meaning                                  |
|-------------------|-----------|--------------------------------------------|
| `status: triage`  | `#ededed` | Not yet reviewed/prioritized                |
| `status: ready`   | `#0e8a16` | Reviewed and ready to be worked on          |
| `status: blocked` | `#b60205` | Blocked on another issue, decision, or dependency |
| `status: in progress` | `#fbca04` | Actively being worked on                |

## Priority

| Label              | Color     | Meaning                          |
|--------------------|-----------|-----------------------------------|
| `priority: high`   | `#e11d21` | Should be addressed soon           |
| `priority: medium` | `#f9d0c4` | Normal priority                    |
| `priority: low`    | `#c2e0c6` | Nice to have, no urgency           |

## Area

| Label              | Color     | Meaning                              |
|---------------------|-----------|----------------------------------------|
| `area: backend`     | `#5319e7` | Spring Boot API                        |
| `area: frontend`    | `#1d76db` | Next.js web app                        |
| `area: infra`       | `#0052cc` | Docker, CI/CD, deployment               |
| `area: architecture`| `#006b75` | Cross-cutting design/ADR-level changes  |

## Applying These Labels

These are documented here (rather than only configured ad hoc in the GitHub UI) so the
label set is reviewable and reproducible. When creating the repository's labels, apply this
table via the GitHub UI or `gh label create` using the `gh` CLI.
