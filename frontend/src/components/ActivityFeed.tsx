import { AlertCircle, Info, TriangleAlert } from "lucide-react";
import { cn } from "@/lib/utils";

export interface ActivityEntry {
  id: string;
  timestamp: string;
  message: string;
  level: "info" | "warn" | "error";
}

interface ActivityFeedProps {
  entries: ActivityEntry[];
}

const levelIcon = {
  info: Info,
  warn: TriangleAlert,
  error: AlertCircle,
} as const;

const levelClasses: Record<ActivityEntry["level"], string> = {
  info: "text-muted-foreground",
  warn: "text-amber-600 dark:text-amber-400",
  error: "text-destructive",
};

export function ActivityFeed({ entries }: ActivityFeedProps) {
  if (entries.length === 0) {
    return (
      <div className="rounded-lg border border-dashed border-border p-6 text-center text-sm text-muted-foreground">
        No activity yet this session.
      </div>
    );
  }

  return (
    <ul className="flex max-h-64 flex-col gap-1 overflow-y-auto rounded-lg border border-border bg-card p-3">
      {entries.map((entry) => {
        const Icon = levelIcon[entry.level];
        return (
          <li
            key={entry.id}
            className="flex items-start gap-2 py-1 text-xs"
          >
            <Icon
              className={cn("mt-0.5 size-3.5 shrink-0", levelClasses[entry.level])}
            />
            <span className="shrink-0 tabular-nums text-muted-foreground">
              {entry.timestamp}
            </span>
            <span className="text-foreground">{entry.message}</span>
          </li>
        );
      })}
    </ul>
  );
}
