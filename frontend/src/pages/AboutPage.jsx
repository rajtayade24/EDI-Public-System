import React from "react";
import { Link } from "react-router-dom";
import {
  ArrowRight,
  Brain,
  ClipboardList,
  Database,
  FilePlus2,
  Laptop,
  LayoutDashboard,
  MapPin,
  ShieldCheck,
  Users,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  PageBreadcrumb,
  PageContainer,
  PageHeading,
  SectionPanel,
} from "@/components/common";
import useAuthStore from "@/store/useAuthStore";

const portalCapabilities = [
  {
    title: "Complaint Registration",
    desc: "Registered citizens can submit complaint text, attach an image file, and provide a location hint or latitude/longitude coordinates.",
    icon: FilePlus2,
  },
  {
    title: "AI-Assisted Triage",
    desc: "When a complaint is submitted, the Flask AI service predicts a suggested category/department and priority level to support routing.",
    icon: Brain,
  },
  {
    title: "Complaint Tracking & History",
    desc: "Citizens can view their submitted complaints, check current status, inspect status timelines, and download PDF reports where enabled.",
    icon: ClipboardList,
  },
  {
    title: "Role-Based Access Control",
    desc: "Separate interfaces and permissions enforce distinct boundaries for Citizen, Officer, Department Admin, and Super Admin accounts.",
    icon: Users,
  },
];

const architectureLayers = [
  {
    title: "Web Frontend",
    desc: "React, Vite, Tailwind CSS, React Router, Zustand, and Radix UI primitives.",
    icon: Laptop,
  },
  {
    title: "Application Backend",
    desc: "Spring Boot REST API with JWT authentication and role-based endpoint guards.",
    icon: ShieldCheck,
  },
  {
    title: "AI Classification Service",
    desc: "Python Flask service supporting department category and priority prediction.",
    icon: Brain,
  },
  {
    title: "Persistence & Storage",
    desc: "Relational database storage for users, departments, complaints, assignments, and audit logs.",
    icon: Database,
  },
  {
    title: "Location & Notifications",
    desc: "Map coordinate selection and WebSocket / Firebase Cloud Messaging notification delivery.",
    icon: MapPin,
  },
];

const roleSummaries = [
  {
    role: "Citizen",
    desc: "Register an account, submit complaints with media and coordinates, track progress, and manage profile addresses.",
  },
  {
    role: "Department Officer",
    desc: "View assigned complaints, review priority and citizen evidence, and update complaint resolution status.",
  },
  {
    role: "Department Admin",
    desc: "Monitor complaints within their department, manage department officers, and review department analytics.",
  },
  {
    role: "Super Admin",
    desc: "Administer users, departments, officers, system-wide complaints, audit logs, and analytics.",
  },
];

const roleDashboardMap = {
  CITIZEN: "/citizen/dashboard",
  OFFICER: "/officer/dashboard",
  DEPARTMENT_ADMIN: "/admin/dashboard",
  SUPER_ADMIN: "/super-admin/dashboard",
};

export default function AboutPage() {
  const { isAuthenticated, user } = useAuthStore();
  const role = (user?.role || "").toUpperCase();
  const canFileComplaint = !isAuthenticated || role === "CITIZEN";
  const dashboardPath = roleDashboardMap[role] || "/";

  return (
    <PageContainer className="space-y-6 py-8">
      <PageBreadcrumb items={[{ label: "Home", to: "/" }, { label: "About" }]} />

      <PageHeading
        sectionLabel="Portal Overview"
        title="About the Public Service Portal"
        description="Factual overview of the grievance registration workflow, role structure, and underlying platform architecture."
        actions={
          canFileComplaint ? (
            <Button asChild>
              <Link to={isAuthenticated ? "/complaint" : "/login?role=citizen"}>
                <span>
                  {isAuthenticated ? "Register Complaint" : "Citizen Login"}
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

      {/* Purpose & Problem/Solution */}
      <div className="grid gap-6 lg:grid-cols-2">
        <SectionPanel
          title="Purpose &amp; Scope"
          description="Why structured digital complaint tracking is used."
        >
          <ul className="space-y-2.5 text-sm leading-6 text-muted-foreground">
            <li>
              • Manual complaint handling makes it difficult for citizens to
              know which department received an issue or its current stage.
            </li>
            <li>
              • Unstructured text complaints require manual triage before work
              can be assigned to an officer.
            </li>
            <li>
              • This portal consolidates submission, triage metadata, status
              updates, and notifications in one accessible record.
            </li>
          </ul>
        </SectionPanel>

        <SectionPanel
          title="How Complaints Are Processed"
          description="Supported workflow across submission and departmental review."
        >
          <ul className="space-y-2.5 text-sm leading-6 text-muted-foreground">
            <li>
              • Citizens submit a complaint description along with an optional
              image and geographic coordinates.
            </li>
            <li>
              • The AI classification service predicts a department category and
              priority label to assist initial routing.
            </li>
            <li>
              • Department administrators and assigned officers review, process,
              and update complaint status through closure.
            </li>
          </ul>
        </SectionPanel>
      </div>

      {/* Capabilities */}
      <SectionPanel
        title="Portal Capabilities"
        description="Functional features implemented in the current application."
      >
        <div className="grid gap-4 md:grid-cols-2">
          {portalCapabilities.map((item) => {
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

      {/* Supported Roles */}
      <SectionPanel
        title="User Roles &amp; Responsibilities"
        description="Access boundaries enforced across portal routes and API endpoints."
      >
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {roleSummaries.map((item) => (
            <div
              key={item.role}
              className="rounded-md border border-border bg-background p-4"
            >
              <h3 className="text-sm font-semibold text-foreground">
                {item.role}
              </h3>
              <p className="mt-1.5 text-sm leading-6 text-muted-foreground">
                {item.desc}
              </p>
            </div>
          ))}
        </div>
      </SectionPanel>

      {/* Architecture */}
      <SectionPanel
        title="System Components"
        description="Technical components powering the portal."
      >
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-5">
          {architectureLayers.map((layer) => {
            const IconComponent = layer.icon;
            return (
              <div
                key={layer.title}
                className="rounded-md border border-border bg-surface-subtle/40 p-4"
              >
                <IconComponent
                  className="h-4 w-4 text-primary"
                  aria-hidden="true"
                />
                <h3 className="mt-2.5 text-sm font-semibold text-foreground">
                  {layer.title}
                </h3>
                <p className="mt-1 text-xs leading-5 text-muted-foreground">
                  {layer.desc}
                </p>
              </div>
            );
          })}
        </div>
      </SectionPanel>
    </PageContainer>
  );
}
