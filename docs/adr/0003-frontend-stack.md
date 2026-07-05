# 0003 — Frontend on Next.js + TypeScript + Tailwind + shadcn/ui

## Status
Accepted

## Context
The frontend needs to render opportunity listings, support future server-side rendering /
SEO for public opportunity pages, and be built with a component system that looks
professional without a dedicated design team.

## Decision
- **Next.js (App Router)** — supports both server-rendered pages (good for SEO on public
  opportunity listings) and client-rendered interactive views, in one framework.
- **TypeScript** — type safety across API contracts shared conceptually with the backend DTOs.
- **Tailwind CSS** — utility-first styling, avoids hand-rolled CSS files drifting out of sync.
- **shadcn/ui** — accessible, unstyled-by-default component primitives that are copied into
  the repo (not an opaque npm dependency), so components can be customized freely.

## Consequences
- The frontend owns no business logic — it only calls the backend REST API and renders
  results. Any "should this opportunity be recommended" logic lives in the backend AI
  recommendation engine, not in frontend code.
- shadcn/ui components live under `frontend/src/components/ui` and are expected to be
  modified directly as the design evolves, rather than treated as a locked vendor library.
