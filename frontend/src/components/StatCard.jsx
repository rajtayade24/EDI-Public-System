import React from "react";
import { Card, CardContent } from "./ui/card";

export default function StatCard({ icon, title, value, description }) {
  const IconComponent = icon;

  return (
    <Card className="rounded-lg border-border bg-card text-card-foreground shadow-xs">
      <CardContent className="flex items-start gap-4 p-5">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-primary/15 bg-primary/10 text-primary">
          {IconComponent ? (
            <IconComponent className="h-5 w-5" aria-hidden="true" />
          ) : null}
        </div>
        <div className="min-w-0">
          <p className="text-sm font-medium text-muted-foreground">{title}</p>
          <p className="mt-1 text-2xl font-bold tracking-tight text-foreground">
            {value}
          </p>
          {description ? (
            <p className="mt-1 text-xs leading-5 text-muted-foreground">
              {description}
            </p>
          ) : null}
        </div>
      </CardContent>
    </Card>
  );
}
