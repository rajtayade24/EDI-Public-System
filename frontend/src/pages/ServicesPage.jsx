import React from "react";
import { Link } from "react-router-dom";
import {
  ArrowRight,
  Bell,
  Brain,
  Clock3,
  FilePlus2,
  FileSearch,
  LayoutDashboard,
  MapPin,
  Upload,
  Users,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  CategoryLabel,
  PageBreadcrumb,
  PageContainer,
  PageHeading,
  PriorityBadge,
  SectionPanel,
  StatusBadge,
} from "@/components/common";
import { COMPLAINT_CATEGORY_OPTIONS } from "@/constants/complaintEnums";
import useAuthStore from "@/store/useAuthStore";

const complaintServices = [
  {
    title: "Complaint Registration",
    desc: "Submit complaint details in text via the citizen complaint form.",
    icon: FilePlus2,
  },
  {
    title: "Image Evidence Upload",
    desc: "Attach an optional supporting photograph with the complaint submission.",
    icon: Upload,
  },
  {
    title: "Map & Geolocation Pinning",
    desc: "Provide a location hint and latitude/longitude coordinates via the map picker or browser GPS.",
    icon: MapPin,
  },
  {
    title: "AI-Assisted Department Classification",
    desc: "The Flask AI service analyses complaint text to suggest a category and department for routing.",
    icon: Brain,
  },
  {
    title: "AI-Assisted Priority Prediction",
    desc: "Predicted priority tags (Low, Medium, High) help staff triage urgent submissions.",
    icon: Clock3,
  },
  {
    title: "Complaint Tracking & Notifications",
    desc: "Track status changes and receive in-app or push notifications when updates are posted.",
    icon: FileSearch,
  },
];

const roleCapabilities = [
  {
    title: "Citizen",
    desc: "File complaints, view personal complaint history, track status timelines, and update profile addresses.",
    icon: Users,
  },
  {
    title: "Department Officer",
    desc: "Access assigned complaints, review location and attachments, and update resolution progress.",
    icon: Bell,
  },
  {
    title: "Department Admin & Super Admin",
    desc: "Monitor complaints, manage officers and departments, review audit logs, and inspect portal analytics.",
    icon: LayoutDashboard,
  },
];

const roleDashboardMap = {
  CITIZEN: "/citizen/dashboard",
  OFFICER: "/officer/dashboard",
  DEPARTMENT_ADMIN: "/admin/dashboard",
  SUPER_ADMIN: "/super-admin/dashboard",
};

export default function ServicesPage() {
  const { isAuthenticated, user } = useAuthStore();
  const role = (user?.role || "").toUpperCase();
  const canFileComplaint = !isAuthenticated || role === "CITIZEN";
  const dashboardPath = roleDashboardMap[role] || "/";

  return (
    <PageContainer className="space-y-6 py-8">
      <PageBreadcrumb
        items={[{ label: "Home", to: "/" }, { label: "Services" }]}
      />

      <PageHeading
        sectionLabel="Portal Services"
        title="Available Complaint &amp; Workflow Services"
        description="Overview of citizen filing capabilities, AI-assisted classification support, and role-based portal workflows."
        actions={
          canFileComplaint ? (
            <Button asChild>
              <Link to={isAuthenticated ? "/complaint" : "/login?role=citizen"}>
                <FilePlus2 className="h-4 w-4" aria-hidden="true" />
                <span>
                  {isAuthenticated ? "Register Complaint" : "Citizen Sign In"}
                </span>
                <ArrowRight className="h-4 w-4" aria-hidden="true" />
              </Link>
            </Button>
          ) : (
            <Button asChild>
              <Link to={dashboardPath}>
                <LayoutDashboard className="h-4 w-4" aria-hidden="true" />
                <span>Open Dashboard</span>
              </Link>
            </Button>
          )
        }
      />

      {/* Complaint Services */}
      <SectionPanel
        title="Complaint Filing &amp; Tracking Services"
        description="Features available when registering and monitoring a complaint."
      >
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {complaintServices.map((item) => {
            const IconComponent = item.icon;
            return (
              <div
                key={item.title}
                className="rounded-md border border-border bg-surface-subtle/50 p-4"
              >
                <div className="flex items-center gap-2.5">
                  <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-sm border border-primary/20 bg-primary/10 text-primary">
                    <IconComponent className="h-4 w-4" aria-hidden="true" />
                  </div>
                  <h3 className="text-sm font-semibold text-foreground">
                    {item.title}
                  </h3>
                </div>
                <p className="mt-2 text-sm leading-6 text-muted-foreground">
                  {item.desc}
                </p>
              </div>
            );
          })}
        </div>
      </SectionPanel>

      {/* Categories, Statuses, Priorities */}
      <div className="grid gap-6 lg:grid-cols-3">
        <SectionPanel
          title="Complaint Categories"
          description="Categories mapped in the complaint system."
        >
          <div className="flex flex-wrap gap-2">
            {COMPLAINT_CATEGORY_OPTIONS.map((cat) => (
              <CategoryLabel key={cat.value} category={cat.value} asBadge />
            ))}
          </div>
        </SectionPanel>

        <SectionPanel
          title="Complaint Statuses"
          description="Statuses used to track complaint lifecycle."
        >
          <div className="flex flex-wrap gap-2">
            <StatusBadge status="PENDING" />
            <StatusBadge status="UNDER_REVIEW" />
            <StatusBadge status="IN_PROGRESS" />
            <StatusBadge status="RESOLVED" />
            <StatusBadge status="REJECTED" />
          </div>
        </SectionPanel>

        <SectionPanel
          title="Priority Levels"
          description="Priority indicators assigned during triage."
        >
          <div className="flex flex-wrap gap-2">
            <PriorityBadge priority="LOW" />
            <PriorityBadge priority="MEDIUM" />
            <PriorityBadge priority="HIGH" />
          </div>
        </SectionPanel>
      </div>

      {/* Role-Based Services */}
      <SectionPanel
        title="Role-Specific Portal Workbenches"
        description="Each user role accesses only the tools authorised for its responsibilities."
      >
        <div className="grid gap-4 md:grid-cols-3">
          {roleCapabilities.map((item) => {
            const IconComponent = item.icon;
            return (
              <div
                key={item.title}
                className="rounded-md border border-border bg-background p-4"
              >
                <div className="flex items-center gap-2.5">
                  <IconComponent
                    className="h-4 w-4 text-primary"
                    aria-hidden="true"
                  />
                  <h3 className="text-sm font-semibold text-foreground">
                    {item.title}
                  </h3>
                </div>
                <p className="mt-2 text-sm leading-6 text-muted-foreground">
                  {item.desc}
                </p>
              </div>
            );
          })}
        </div>
      </SectionPanel>
    </PageContainer>
  );
}
