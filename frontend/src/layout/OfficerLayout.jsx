import React from "react";
import {
  BarChart3,
  ClipboardList,
  LayoutDashboard,
  ListFilter,
  User,
} from "lucide-react";
import RolePortalShell from "@/layout/RolePortalShell";

const navItems = [
  {
    label: "Overview",
    path: "/officer/dashboard",
    icon: LayoutDashboard,
  },
  {
    label: "Assigned Complaints",
    path: "/officer/assigned",
    icon: ClipboardList,
  },
  {
    label: "Analytics",
    path: "/officer/analytics",
    icon: BarChart3,
  },
  {
    label: "Profile",
    path: "/me",
    icon: User,
  },
];

function resolveOfficerBreadcrumbs(pathname) {
  const base = [{ label: "Officer Portal", to: "/officer/dashboard" }];

  if (pathname === "/officer/dashboard") {
    return [...base, { label: "Overview" }];
  }
  if (pathname === "/officer/assigned") {
    return [...base, { label: "Assigned Complaints" }];
  }
  if (pathname === "/officer/analytics") {
    return [...base, { label: "Analytics" }];
  }
  if (pathname.startsWith("/officer/complaints/")) {
    return [
      ...base,
      { label: "Assigned Complaints", to: "/officer/assigned" },
      { label: "Complaint Management" },
    ];
  }
  return base;
}

export default function OfficerLayout() {
  return (
    <RolePortalShell
      roleLabel="Officer"
      badgeVariant="info"
      portalTitle="Officer Workbench"
      portalSubtitle="Review assigned complaints and update resolution status."
      dashboardPath="/officer/dashboard"
      navItems={navItems}
      resolveBreadcrumbs={resolveOfficerBreadcrumbs}
      noticeTitle="Handling Reminder"
      noticeText="Prioritize high-severity assignments and record clear status remarks for citizen visibility."
      noticeIcon={ListFilter}
    />
  );
}
