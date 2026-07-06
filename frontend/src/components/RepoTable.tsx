import { Star } from "lucide-react";
import type { RepositoryResponse } from "@/lib/api";

interface RepoRow {
  repository: RepositoryResponse;
  openIssues: number;
  healthScore: number | null;
}

interface RepoTableProps {
  rows: RepoRow[];
}

function healthTone(score: number | null) {
  if (score === null) return "text-muted-foreground";
  if (score >= 70) return "text-emerald-600 dark:text-emerald-400";
  if (score >= 40) return "text-amber-600 dark:text-amber-400";
  return "text-destructive";
}

export function RepoTable({ rows }: RepoTableProps) {
  if (rows.length === 0) {
    return (
      <div className="rounded-lg border border-dashed border-border p-8 text-center text-sm text-muted-foreground">
        No repositories scanned yet. Trigger a scan to get started.
      </div>
    );
  }

  return (
    <div className="overflow-x-auto rounded-lg border border-border">
      <table className="w-full min-w-[640px] text-sm">
        <thead>
          <tr className="border-b border-border bg-muted/50 text-left text-xs font-medium text-muted-foreground">
            <th className="px-4 py-2.5">Repository</th>
            <th className="px-4 py-2.5">Stars</th>
            <th className="px-4 py-2.5">Open Issues</th>
            <th className="px-4 py-2.5">Open PRs</th>
            <th className="px-4 py-2.5">Health</th>
          </tr>
        </thead>
        <tbody>
          {rows.map(({ repository, openIssues, healthScore }) => (
            <tr
              key={repository.id}
              className="border-b border-border last:border-0 hover:bg-muted/30"
            >
              <td className="px-4 py-3">
                <a
                  href={repository.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="font-medium text-foreground hover:underline"
                >
                  {repository.fullName}
                </a>
                {repository.description ? (
                  <p className="mt-0.5 line-clamp-1 max-w-xs text-xs text-muted-foreground">
                    {repository.description}
                  </p>
                ) : null}
              </td>
              <td className="px-4 py-3 text-muted-foreground">
                <span className="inline-flex items-center gap-1">
                  <Star className="size-3.5" />
                  {repository.stars.toLocaleString()}
                </span>
              </td>
              <td className="px-4 py-3 text-muted-foreground">
                {openIssues}
              </td>
              <td className="px-4 py-3 text-muted-foreground">
                <span title="Pull request data is not exposed by the API yet">
                  —
                </span>
              </td>
              <td className={`px-4 py-3 font-medium ${healthTone(healthScore)}`}>
                {healthScore === null ? "—" : healthScore.toFixed(0)}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
