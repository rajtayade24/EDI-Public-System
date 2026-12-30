import React from "react";
import {
  AlertTriangle,
  ClipboardList,
  FilePlus2,
  LayoutDashboard,
  User,
} from "lucide-react";
import RolePortalShell from "@/layout/RolePortalShell";

const navItems = [
  {
    label: "Dashboard",
    path: "/citizen/dashboard",
    icon: LayoutDashboard,
  },
  {
    label: "File Complaint",
    path: "/complaint",
    icon: FilePlus2,
  },
  {
    label: "My Complaints",
    path: "/citizen/my-complaints",
    icon: ClipboardList,
  },
  {
    label: "Profile",
    path: "/me",
    icon: User,
  },
];

function resolveCitizenBreadcrumbs(pathname) {
  const base = [{ label: "Citizen Portal", to: "/citizen/dashboard" }];

  if (pathname === "/citizen" || pathname === "/citizen/dashboard") {
    return [...base, { label: "Dashboard" }];
  }
  if (pathname === "/citizen/my-complaints") {
    return [...base, { label: "My Complaints" }];
  }
  if (pathname.startsWith("/citizen/complaints/") && pathname.endsWith("/track")) {
    return [
      ...base,
      { label: "My Complaints", to: "/citizen/my-complaints" },
      { label: "Complaint Tracking" },
    ];
  }
  if (pathname.startsWith("/citizen/complaints/")) {
    return [
      ...base,
      { label: "My Complaints", to: "/citizen/my-complaints" },
      { label: "Complaint Details" },
    ];
  }
  return base;
}

export default function CitizenLayout() {
  return (
    <RolePortalShell
      roleLabel="Citizen"
      badgeVariant="success"
      portalTitle="Citizen Portal"
      portalSubtitle="Register complaints, track status updates, and manage your profile."
      dashboardPath="/citizen/dashboard"
      navItems={navItems}
      resolveBreadcrumbs={resolveCitizenBreadcrumbs}
      noticeTitle="Submission Tip"
      noticeText="Include clear issue descriptions and accurate location details to assist department classification."
      noticeIcon={AlertTriangle}
    />
  );
}
