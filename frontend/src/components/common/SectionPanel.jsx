import React from "react";
import { cn } from "@/lib/utils";

export default function SectionPanel({
  title,
  description,
  icon,
  actions,
  children,
  className,
  bodyClassName,
}) {
  const IconComponent = icon;
  const hasHeader = Boolean(title || description || IconComponent || actions);

  return (
    <section
      className={cn(
        "rounded-lg border border-border bg-card text-card-foreground shadow-xs",
        className
      )}
    >
      {hasHeader ? (
        <div className="flex flex-col gap-2 border-b border-border bg-surface-subtle/60 px-5 py-3.5 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex min-w-0 items-start gap-2.5">
            {IconComponent ? (
              <IconComponent
                className="mt-0.5 h-4 w-4 shrink-0 text-primary"
                aria-hidden="true"
              />
            ) : null}
            <div className="min-w-0">
              {title ? (
                <h2 className="text-base font-semibold leading-snug text-foreground">
                  {title}
                </h2>
              ) : null}
              {description ? (
                <p className="mt-0.5 text-xs leading-5 text-muted-foreground sm:text-sm">
                  {description}
                </p>
              ) : null}
            </div>
          </div>

          {actions ? (
            <div className="flex shrink-0 flex-wrap items-center gap-2">
              {actions}
            </div>
          ) : null}
        </div>
      ) : null}

      <div className={cn("p-5", bodyClassName)}>{children}</div>
    </section>
  );
}
