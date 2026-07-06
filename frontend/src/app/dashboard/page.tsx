"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import {
  BookMarked,
  CircleCheck,
  CircleX,
  ListTodo,
  Sparkles,
} from "lucide-react";
import { Sidebar } from "@/components/Sidebar";
import { StatCard } from "@/components/StatCard";
import { RepoTable } from "@/components/RepoTable";
import { HealthScoreChart } from "@/components/HealthScoreChart";
import { OpportunityFeed } from "@/components/OpportunityFeed";
import { ActivityFeed, type ActivityEntry } from "@/components/ActivityFeed";
import { Button } from "@/components/ui/button";
import {
  getBackendHealth,
  getGithubHealth,
  getIssueCount,
  getIssueRecommendations,
  getMetricsSummary,
  getRepositories,
  getRepositoryMetrics,
  getUsers,
  scanRepository,
  type IssueRecommendationResponse,
  type RepositoryResponse,
} from "@/lib/api";

const GITHUB_HEALTH_POLL_MS = 30_000;
const SCAN_REFRESH_DELAY_MS = 20_000;

function timestamp() {
  return new Date().toLocaleTimeString();
}

export default function DashboardPage() {
  const [repositories, setRepositories] = useState<RepositoryResponse[]>([]);
  const [healthScores, setHealthScores] = useState<Record<string, number | null>>({});
  const [openIssueCounts, setOpenIssueCounts] = useState<Record<string, number>>({});
  const [totalIssues, setTotalIssues] = useState<number | null>(null);
  const [recommendations, setRecommendations] = useState<IssueRecommendationResponse[]>([]);
  const [backendUp, setBackendUp] = useState<boolean | null>(null);
  const [userId, setUserId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState<string | null>(null);
  const [activity, setActivity] = useState<ActivityEntry[]>([]);

  const [scanOwner, setScanOwner] = useState("octocat");
  const [scanRepo, setScanRepo] = useState("Hello-World");
  const [scanning, setScanning] = useState(false);

  const logActivity = useCallback(
    (message: string, level: ActivityEntry["level"] = "info") => {
      setActivity((prev) =>
        [{ id: crypto.randomUUID(), timestamp: timestamp(), message, level }, ...prev].slice(
          0,
          50,
        ),
      );
    },
    [],
  );

  const loadDashboard = useCallback(async () => {
    try {
      const [health, repos, summary, issueCount, users] = await Promise.all([
        getBackendHealth().catch(() => ({ status: "DOWN" })),
        getRepositories(),
        getMetricsSummary().catch(() => null),
        getIssueCount().catch(() => null),
        getUsers().catch(() => []),
      ]);

      setBackendUp(health.status === "UP");
      setRepositories(repos);
      setTotalIssues(issueCount);
      setLoadError(null);

      if (summary) {
        logActivity(
          `Metrics summary: ${summary.totalRepositoriesAnalyzed} repositories analyzed, avg health ${summary.averageHealthScore.toFixed(1)}`,
        );
      }

      const scores = await Promise.all(
        repos.map(async (repo) => {
          const metrics = await getRepositoryMetrics(repo.id);
          return [repo.id, metrics?.healthScore ?? null] as const;
        }),
      );
      setHealthScores(Object.fromEntries(scores));

      const activeUser = users[0] ?? null;
      setUserId(activeUser?.id ?? null);

      if (activeUser) {
        const recs = await getIssueRecommendations({ userId: activeUser.id, limit: 20 });
        setRecommendations(recs);

        const counts: Record<string, number> = {};
        for (const rec of recs) {
          const repoId = rec.issue.repository.id;
          if (rec.issue.status === "OPEN") {
            counts[repoId] = (counts[repoId] ?? 0) + 1;
          }
        }
        setOpenIssueCounts(counts);
      } else {
        setRecommendations([]);
      }
    } catch (error) {
      setBackendUp(false);
      setLoadError(
        error instanceof Error ? error.message : "Failed to reach the backend API",
      );
      logActivity("Failed to load dashboard data from backend", "error");
    } finally {
      setLoading(false);
    }
  }, [logActivity]);

  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect -- initial data fetch on mount
    void loadDashboard();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    const poll = async () => {
      try {
        const health = await getGithubHealth();
        logActivity(
          `GitHub API quota: ${health.remaining}/${health.limit} remaining (${health.status})`,
          health.status === "DOWN" ? "error" : health.status === "DEGRADED" ? "warn" : "info",
        );
      } catch {
        logActivity("Unable to reach GitHub health endpoint", "warn");
      }
    };
    const interval = setInterval(poll, GITHUB_HEALTH_POLL_MS);
    return () => clearInterval(interval);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function handleScanSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (!scanOwner.trim() || !scanRepo.trim()) return;

    setScanning(true);
    try {
      const message = await scanRepository(scanOwner.trim(), scanRepo.trim());
      logActivity(message);
      window.setTimeout(() => {
        logActivity(`Refreshing dashboard data after scan of ${scanOwner}/${scanRepo}`);
        void loadDashboard();
      }, SCAN_REFRESH_DELAY_MS);
    } catch (error) {
      logActivity(
        `Scan request failed: ${error instanceof Error ? error.message : "unknown error"}`,
        "error",
      );
    } finally {
      setScanning(false);
    }
  }

  const repoRows = useMemo(
    () =>
      repositories.map((repository) => ({
        repository,
        openIssues: openIssueCounts[repository.id] ?? 0,
        healthScore: healthScores[repository.id] ?? null,
      })),
    [repositories, openIssueCounts, healthScores],
  );

  return (
    <div className="flex h-screen overflow-hidden bg-background">
      <Sidebar />
      <main className="flex-1 overflow-y-auto p-6">
        <header className="mb-6 flex items-center justify-between">
          <div>
            <h1 className="text-xl font-semibold tracking-tight text-foreground">
              System Overview
            </h1>
            <p className="text-sm text-muted-foreground">
              GitHub Intelligence Engine &amp; Recommendation dashboard
            </p>
          </div>
        </header>

        {loadError ? (
          <div className="mb-6 rounded-lg border border-destructive/30 bg-destructive/10 px-4 py-3 text-sm text-destructive">
            {loadError} — is the backend running at{" "}
            <code>{process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080"}</code>?
          </div>
        ) : null}

        {/* SECTION 1: System overview */}
        <section className="mb-8 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <StatCard
            label="Repositories Scanned"
            value={loading ? "…" : repositories.length}
            icon={BookMarked}
          />
          <StatCard
            label="Issues Found"
            value={loading ? "…" : totalIssues ?? "—"}
            icon={ListTodo}
          />
          <StatCard
            label="Recommendations"
            value={loading ? "…" : recommendations.length}
            icon={Sparkles}
            tone="positive"
          />
          <StatCard
            label="System Status"
            value={backendUp === null ? "…" : backendUp ? "UP" : "DOWN"}
            icon={backendUp ? CircleCheck : CircleX}
            tone={backendUp ? "positive" : "negative"}
          />
        </section>

        {/* SECTION 2: Repositories */}
        <section className="mb-8">
          <div className="mb-3 flex flex-wrap items-center justify-between gap-3">
            <h2 className="text-sm font-semibold text-foreground">Repositories</h2>
            <form onSubmit={handleScanSubmit} className="flex items-center gap-2">
              <input
                value={scanOwner}
                onChange={(e) => setScanOwner(e.target.value)}
                placeholder="owner"
                className="h-8 w-28 rounded-md border border-input bg-background px-2 text-sm outline-none focus-visible:ring-3 focus-visible:ring-ring/50"
              />
              <span className="text-muted-foreground">/</span>
              <input
                value={scanRepo}
                onChange={(e) => setScanRepo(e.target.value)}
                placeholder="repo"
                className="h-8 w-32 rounded-md border border-input bg-background px-2 text-sm outline-none focus-visible:ring-3 focus-visible:ring-ring/50"
              />
              <Button type="submit" size="sm" disabled={scanning}>
                {scanning ? "Scanning…" : "Scan Repository"}
              </Button>
            </form>
          </div>
          <RepoTable rows={repoRows} />
          <div className="mt-4">
            <HealthScoreChart
              data={repoRows.map(({ repository, healthScore }) => ({
                name: repository.name,
                healthScore: healthScore ?? 0,
              }))}
            />
          </div>
        </section>

        <div className="grid grid-cols-1 gap-8 lg:grid-cols-2">
          {/* SECTION 3: Opportunities */}
          <section>
            <h2 className="mb-3 text-sm font-semibold text-foreground">
              Opportunity Feed
              {userId ? null : (
                <span className="ml-2 text-xs font-normal text-muted-foreground">
                  (no user profile found)
                </span>
              )}
            </h2>
            <OpportunityFeed recommendations={recommendations} />
          </section>

          {/* SECTION 4: Live activity (optional) */}
          <section>
            <h2 className="mb-3 text-sm font-semibold text-foreground">
              Live Activity Feed
            </h2>
            <ActivityFeed entries={activity} />
          </section>
        </div>
      </main>
    </div>
  );
}
