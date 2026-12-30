import React from "react";
import { AlertTriangle, ArrowDown, Circle, Minus } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { getPriorityMeta } from "@/constants/complaintEnums";
import { cn } from "@/lib/utils";

const PRIORITY_ICONS = {
  low: ArrowDown,
  medium: Minus,
  high: AlertTriangle,
  unknown: Circle,
};

export default function PriorityBadge({
  priority,
  showIcon = true,
  className,
}) {
  const meta = getPriorityMeta(priority);
  const Icon = PRIORITY_ICONS[meta.iconKey] || Circle;

  return (
    <Badge
      variant={meta.badgeVariant}
      data-priority={meta.apiValue}
      className={cn("font-medium", className)}
    >
      {showIcon ? <Icon className="h-3.5 w-3.5 shrink-0" aria-hidden="true" /> : null}
      <span>{meta.label}</span>
    </Badge>
  );
}
