import React from "react";
import { cn } from "@/lib/utils";

export default function PageHeading({
  title,
  description,
  sectionLabel,
  actions,
  className,
}) {
  return (
    <div
      className={cn(
        "flex flex-col gap-3 border-b border-border pb-4 sm:flex-row sm:items-end sm:justify-between",
        className
      )}
    >
      <div className="min-w-0 space-y-1">
        {sectionLabel ? (
          <p className="text-xs font-semibold uppercase tracking-wider text-secondary-blue">
            {sectionLabel}
          </p>
        ) : null}
        <h1 className="portal-heading-1">{title}</h1>
        {description ? (
          <p className="max-w-3xl text-sm leading-6 text-muted-foreground">
            {description}
          </p>
        ) : null}
      </div>

      {actions ? (
        <div className="flex shrink-0 flex-wrap items-center gap-2">
          {actions}
        </div>
      ) : null}
    </div>
  );
}
