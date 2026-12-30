import React from "react";
import { ShieldCheck } from "lucide-react";
import { Badge } from "@/components/ui/badge";

const roleMeta = {
  CITIZEN: {
    title: "Public Service Portal",
    subtitle: "Citizen Grievance & Service Portal",
    badge: "Citizen",
    badgeVariant: "success",
  },
  OFFICER: {
    title: "Public Service Portal",
    subtitle: "Officer Operations Workbench",
    badge: "Officer",
    badgeVariant: "info",
  },
  DEPARTMENT_ADMIN: {
    title: "Public Service Portal",
    subtitle: "Department Administration Console",
    badge: "Department Admin",
    badgeVariant: "secondary",
  },
  SUPER_ADMIN: {
    title: "Public Service Portal",
    subtitle: "System Administration Console",
    badge: "Super Admin",
    badgeVariant: "destructive",
  },
};

const LogoBar = ({ role }) => {
  const meta = roleMeta[role] || {
    title: "Public Service Portal",
    subtitle: "Citizen Grievance Registration & Tracking",
    badge: null,
    badgeVariant: "neutral",
  };

  return (
    <div className="flex items-center gap-3">
      <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-primary/20 bg-primary text-primary-foreground">
        <ShieldCheck className="h-5 w-5" aria-hidden="true" />
      </div>

      <div className="min-w-0 leading-tight">
        <div className="flex items-center gap-2">
          <span className="truncate text-base font-bold tracking-tight text-foreground sm:text-lg">
            {meta.title}
          </span>
          {meta.badge ? (
            <Badge
              variant={meta.badgeVariant}
              className="hidden sm:inline-flex"
            >
              {meta.badge}
            </Badge>
          ) : null}
        </div>
        <p className="truncate text-xs text-muted-foreground sm:text-sm">
          {meta.subtitle}
        </p>
      </div>
    </div>
  );
};

export default LogoBar;
