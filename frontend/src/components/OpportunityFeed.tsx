import { ExternalLink, Sparkles } from "lucide-react";
import { cn } from "@/lib/utils";
import type { Difficulty, IssueRecommendationResponse } from "@/lib/api";

interface OpportunityFeedProps {
  recommendations: IssueRecommendationResponse[];
}

const difficultyClasses: Record<Difficulty, string> = {
  BEGINNER: "bg-emerald-500/10 text-emerald-600 dark:text-emerald-400",
  INTERMEDIATE: "bg-blue-500/10 text-blue-600 dark:text-blue-400",
  ADVANCED: "bg-amber-500/10 text-amber-600 dark:text-amber-400",
  EXPERT: "bg-destructive/10 text-destructive",
};

function scoreTone(score: number) {
  if (score >= 70) return "text-emerald-600 dark:text-emerald-400";
  if (score >= 40) return "text-amber-600 dark:text-amber-400";
  return "text-muted-foreground";
}

export function OpportunityFeed({ recommendations }: OpportunityFeedProps) {
  if (recommendations.length === 0) {
    return (
      <div className="rounded-lg border border-dashed border-border p-8 text-center text-sm text-muted-foreground">
        No recommendations yet. Scan a repository to generate opportunities.
      </div>
    );
  }

  return (
    <ul className="flex flex-col gap-2">
      {recommendations.map(({ issue, score }) => (
        <li
          key={issue.id}
          className="rounded-lg border border-border bg-card p-3.5"
        >
          <div className="flex items-start justify-between gap-3">
            <div className="min-w-0">
              <a
                href={issue.htmlUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1.5 font-medium text-foreground hover:underline"
              >
                <span className="truncate">{issue.title}</span>
                <ExternalLink className="size-3.5 shrink-0 text-muted-foreground" />
              </a>
              <p className="mt-0.5 text-xs text-muted-foreground">
                {issue.repository.fullName} · #{issue.number}
              </p>
            </div>
            <div
              className={cn(
                "flex shrink-0 items-center gap-1 text-sm font-semibold",
                scoreTone(score.finalScore),
              )}
            >
              <Sparkles className="size-3.5" />
              {score.finalScore.toFixed(0)}
            </div>
          </div>
          <div className="mt-2 flex items-center gap-2">
            <span
              className={cn(
                "rounded-full px-2 py-0.5 text-xs font-medium",
                issue.difficulty
                  ? difficultyClasses[issue.difficulty]
                  : "bg-muted text-muted-foreground",
              )}
            >
              {issue.difficulty ?? "UNSCORED"}
            </span>
            {issue.labels.slice(0, 3).map((label) => (
              <span
                key={label.id}
                className="rounded-full bg-muted px-2 py-0.5 text-xs text-muted-foreground"
              >
                {label.name}
              </span>
            ))}
          </div>
        </li>
      ))}
    </ul>
  );
}
