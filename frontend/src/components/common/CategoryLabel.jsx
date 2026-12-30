import React from "react";
import { Badge } from "@/components/ui/badge";
import { getCategoryMeta } from "@/constants/complaintEnums";
import { cn } from "@/lib/utils";

export default function CategoryLabel({
  category,
  asBadge = false,
  className,
}) {
  const meta = getCategoryMeta(category);

  if (asBadge) {
    return (
      <Badge
        variant="outline"
        data-category={meta.apiValue}
        className={cn("font-medium", className)}
      >
        {meta.label}
      </Badge>
    );
  }

  return (
    <span data-category={meta.apiValue} className={cn("text-foreground", className)}>
      {meta.label}
    </span>
  );
}
