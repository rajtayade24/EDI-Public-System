import React from "react";
import { Inbox } from "lucide-react";
import { cn } from "@/lib/utils";

export default function EmptyState({
  icon = Inbox,
  title = "No records found",
  description,
  action,
  className,
}) {
  const IconComponent = icon;

  return (
    <div
      className={cn(
        "flex flex-col items-center justify-center rounded-lg border border-dashed border-border bg-surface-subtle/50 px-6 py-10 text-center",
        className
      )}
    >
      <div className="flex h-11 w-11 items-center justify-center rounded-md border border-border bg-card text-muted-foreground">
        <IconComponent className="h-5 w-5" aria-hidden="true" />
      </div>
      <h3 className="mt-4 text-base font-semibold text-foreground">{title}</h3>
      {description ? (
        <p className="mt-1.5 max-w-md text-sm leading-6 text-muted-foreground">
          {description}
        </p>
      ) : null}
      {action ? <div className="mt-4">{action}</div> : null}
    </div>
  );
}
