import React from "react";
import {
  CheckCircle2,
  Circle,
  Clock3,
  FileSearch,
  RefreshCw,
  XCircle,
} from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { getStatusMeta } from "@/constants/complaintEnums";
import { cn } from "@/lib/utils";

const STATUS_ICONS = {
  pending: Clock3,
  under_review: FileSearch,
  in_progress: RefreshCw,
  resolved: CheckCircle2,
  rejected: XCircle,
  unknown: Circle,
};

export default function StatusBadge({ status, showIcon = true, className }) {
  const meta = getStatusMeta(status);
  const Icon = STATUS_ICONS[meta.iconKey] || Circle;

  return (
    <Badge
      variant={meta.badgeVariant}
      data-status={meta.apiValue}
      className={cn("font-medium", className)}
    >
      {showIcon ? <Icon className="h-3.5 w-3.5 shrink-0" aria-hidden="true" /> : null}
      <span>{meta.label}</span>
    </Badge>
  );
}
