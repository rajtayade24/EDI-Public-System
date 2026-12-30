import React from "react";
import {
  AlertTriangle,
  BarChart3,
  ClipboardList,
  LayoutDashboard,
  User,
  Users,
} from "lucide-react";
import RolePortalShell from "@/layout/RolePortalShell";

const navItems = [
  {
    label: "Dashboard",
    path: "/admin/dashboard",
    icon: LayoutDashboard,
  },
  {
    label: "Department Complaints",
    path: "/admin/complaints",
    icon: ClipboardList,
  },
  {
    label: "Officers",
    path: "/admin/officers",
    icon: Users,
  },
  {
    label: "Analytics",
    path: "/admin/analytics",
    icon: BarChart3,
  },
  {
    label: "Profile",
    path: "/me",
    icon: User,
  },
];

function resolveAdminBreadcrumbs(pathname) {
  const base = [{ label: "Department Admin", to: "/admin/dashboard" }];

  if (pathname === "/admin/dashboard") {
    return [...base, { label: "Dashboard" }];
  }
  if (pathname === "/admin/complaints") {
    return [...base, { label: "Department Complaints" }];
  }
  if (pathname === "/admin/officers") {
    return [...base, { label: "Officers" }];
  }
  if (pathname === "/admin/analytics") {
    return [...base, { label: "Analytics" }];
  }
  if (pathname.startsWith("/admin/complaints/")) {
    return [
      ...base,
      { label: "Department Complaints", to: "/admin/complaints" },
      { label: "Complaint Management" },
    ];
  }
  return base;
}

export default function AdminLayout() {
  return (
    <RolePortalShell
      roleLabel="Department Admin"
      badgeVariant="secondary"
      portalTitle="Department Control Center"
      portalSubtitle="Supervise department complaints, officers, and operational analytics."
      dashboardPath="/admin/dashboard"
      navItems={navItems}
      resolveBreadcrumbs={resolveAdminBreadcrumbs}
      noticeTitle="Administration Note"
      noticeText="Ensure officer assignments and department updates follow authorized workflows. Department audit logs route is not active in this shell."
      noticeIcon={AlertTriangle}
    />
  );
}
