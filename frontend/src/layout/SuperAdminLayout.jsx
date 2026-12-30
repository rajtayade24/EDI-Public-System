import React from "react";
import {
  BarChart3,
  Building2,
  ClipboardList,
  LayoutDashboard,
  ScrollText,
  ShieldCheck,
  User,
  Users,
} from "lucide-react";
import RolePortalShell from "@/layout/RolePortalShell";

const navItems = [
  {
    label: "Overview",
    path: "/super-admin/dashboard",
    icon: LayoutDashboard,
  },
  {
    label: "All Complaints",
    path: "/super-admin/complaints",
    icon: ClipboardList,
  },
  {
    label: "Users",
    path: "/super-admin/users",
    icon: Users,
  },
  {
    label: "Departments",
    path: "/super-admin/departments",
    icon: Building2,
  },
  {
    label: "Officers",
    path: "/super-admin/officers",
    icon: Users,
  },
  {
    label: "Analytics",
    path: "/super-admin/analytics",
    icon: BarChart3,
  },
  {
    label: "Audit Logs",
    path: "/super-admin/logs",
    icon: ScrollText,
  },
  {
    label: "Profile",
    path: "/me",
    icon: User,
  },
];

function resolveSuperAdminBreadcrumbs(pathname) {
  const base = [{ label: "Super Admin Console", to: "/super-admin/dashboard" }];

  if (pathname === "/super-admin/dashboard") {
    return [...base, { label: "Overview" }];
  }
  if (pathname === "/super-admin/complaints") {
    return [...base, { label: "All Complaints" }];
  }
  if (pathname === "/super-admin/users") {
    return [...base, { label: "Users" }];
  }
  if (pathname === "/super-admin/departments") {
    return [...base, { label: "Departments" }];
  }
  if (pathname === "/super-admin/officers") {
    return [...base, { label: "Officers" }];
  }
  if (pathname === "/super-admin/analytics") {
    return [...base, { label: "Analytics" }];
  }
  if (pathname === "/super-admin/logs") {
    return [...base, { label: "Audit Logs" }];
  }
  if (pathname.startsWith("/super-admin/complaints/")) {
    return [
      ...base,
      { label: "All Complaints", to: "/super-admin/complaints" },
      { label: "Complaint Management" },
    ];
  }
  return base;
}

export default function SuperAdminLayout() {
  return (
    <RolePortalShell
      roleLabel="Super Admin"
      badgeVariant="destructive"
      portalTitle="Super Admin Console"
      portalSubtitle="Administer users, departments, officers, complaints, and audit logs."
      dashboardPath="/super-admin/dashboard"
      navItems={navItems}
      resolveBreadcrumbs={resolveSuperAdminBreadcrumbs}
      noticeTitle="System Scope"
      noticeText="System Settings is unavailable because no active settings route or API is configured in this deployment."
      noticeIcon={ShieldCheck}
    />
  );
}
