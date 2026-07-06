# OpenSourceRadarAI — Frontend

Next.js dashboard for the OpenSourceRadarAI GitHub Intelligence Engine & Recommendation system.

## Getting started

```bash
npm install
npm run dev
```

Open [http://localhost:3000](http://localhost:3000) — it redirects to `/dashboard`.

## Configuration

Copy `.env.example` to `.env.local` and point it at your backend:

```bash
cp .env.example .env.local
```

| Variable | Description | Default |
|---|---|---|
| `NEXT_PUBLIC_API_BASE_URL` | Base URL of the OpenSourceRadarAI backend (no trailing slash, no `/api/v1` suffix) | `http://localhost:8080` |

## Scripts

- `npm run dev` — start the dev server
- `npm run build` — production build
- `npm run lint` — lint the codebase

## Deployment

Deployed via [Vercel](https://vercel.com). Set `NEXT_PUBLIC_API_BASE_URL` to the deployed backend's URL in the Vercel project's environment variables.
