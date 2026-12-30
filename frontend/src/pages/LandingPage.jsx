import React from "react";
import { Link } from "react-router-dom";
import {
  ArrowRight,
  Bell,
  Building2,
  CheckCircle2,
  ClipboardCheck,
  Cpu,
  FilePlus2,
  FileSearch,
  LayoutDashboard,
  MapPin,
  Shield,
  User,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  PageContainer,
  SectionPanel,
  StatusBadge,
  CategoryLabel,
} from "@/components/common";
import { COMPLAINT_CATEGORY_OPTIONS } from "@/constants/complaintEnums";
import useAuthStore from "@/store/useAuthStore";

const workflowSteps = [
  {
    step: "01",
    title: "Register Complaint",
    desc: "Submit issue details in text, optionally attach an image, and provide a location hint or map coordinates.",
    icon: FilePlus2,
  },
  {
    step: "02",
    title: "AI-Assisted Triage",
    desc: "The AI classification service suggests the relevant department category and priority level to assist routing.",
    icon: Cpu,
  },
  {
    step: "03",
    title: "Department Handling",
    desc: "Department administrators and assigned officers review the complaint and record progress updates.",
    icon: ClipboardCheck,
  },
  {
    step: "04",
    title: "Status Tracking & Closure",
    desc: "Citizens monitor status transitions and notifications through resolution or closure.",
    icon: CheckCircle2,
  },
];

const citizenServices = [
  {
    title: "Structured Complaint Filing",
    desc: "Submit grievances with plain-text descriptions, photo proof, and map or GPS coordinates.",
    icon: FilePlus2,
  },
  {
    title: "Complaint Status Tracking",
    desc: "Review current status, assignment details, and history updates from your complaint list.",
    icon: FileSearch,
  },
  {
    title: "Location & Map Pinning",
    desc: "Pin exact coordinates using the map picker or device geolocation for field inspection.",
    icon: MapPin,
  },
  {
    title: "Status Notifications",
    desc: "Receive in-app and browser notifications when complaint status or assignments change.",
    icon: Bell,
  },
];

const roleAccessCards = [
  {
    title: "Citizen",
    desc: "Register new complaints, attach location and photo evidence, and track status updates.",
    href: "/login?role=citizen",
    actionLabel: "Citizen Sign In / Register",
    icon: User,
  },
  {
    title: "Department Officer",
    desc: "View complaints assigned to you, update work status, and review department workload.",
    href: "/login?role=officer",
    actionLabel: "Officer Sign In",
    icon: Building2,
  },
  {
    title: "Department Admin",
    desc: "Oversee department complaints, manage officers, and inspect department analytics.",
    href: "/login?role=admin",
    actionLabel: "Department Admin Sign In",
    icon: Shield,
  },
];

const roleDashboardMap = {
  CITIZEN: { path: "/citizen/dashboard", label: "Citizen Dashboard" },
  OFFICER: { path: "/officer/dashboard", label: "Officer Dashboard" },
  DEPARTMENT_ADMIN: { path: "/admin/dashboard", label: "Admin Dashboard" },
  SUPER_ADMIN: { path: "/super-admin/dashboard", label: "Super Admin Dashboard" },
};

export default function LandingPage() {
  const { isAuthenticated, user } = useAuthStore();
  const role = (user?.role || "").toUpperCase();
  const canFileComplaint = !isAuthenticated || role === "CITIZEN";
  const dashboardTarget = roleDashboardMap[role] || null;

  return (
    <PageContainer className="space-y-8 py-8">
      {/* Formal Portal Banner */}
      <section className="rounded-lg border border-border bg-card shadow-xs">
        <div className="grid gap-6 p-6 lg:grid-cols-12 lg:p-8">
          <div className="space-y-4 lg:col-span-7">
            <p className="text-xs font-semibold uppercase tracking-wider text-secondary-blue">
              Citizen Grievance &amp; Service Delivery Portal
            </p>
            <h1 className="portal-heading-1">
              Public Complaint Registration and Tracking Portal
            </h1>
            <p className="portal-body max-w-2xl text-muted-foreground">
              A unified platform for submitting public-service complaints,
              recording location and photo evidence, assisting department triage
              through AI classification, and tracking handling progress across
              authorised roles.
            </p>

            <div className="flex flex-wrap items-center gap-3 pt-2">
              {canFileComplaint ? (
                <>
                  <Button asChild size="lg">
                    <Link to={isAuthenticated ? "/complaint" : "/login?role=citizen"}>
                      <FilePlus2 className="h-4 w-4" aria-hidden="true" />
                      <span>
                        {isAuthenticated
                          ? "Register a Complaint"
                          : "Login to Register Complaint"}
                      </span>
                      <ArrowRight className="h-4 w-4" aria-hidden="true" />
                    </Link>
                  </Button>

                  {isAuthenticated && dashboardTarget ? (
                    <Button asChild variant="outline" size="lg">
                      <Link to={dashboardTarget.path}>
                        <LayoutDashboard className="h-4 w-4" aria-hidden="true" />
                        <span>{dashboardTarget.label}</span>
                      </Link>
                    </Button>
                  ) : (
                    <Button asChild variant="outline" size="lg">
                      <Link to="/services">View Services</Link>
                    </Button>
                  )}
                </>
              ) : (
                <>
                  {dashboardTarget ? (
                    <Button asChild size="lg">
                      <Link to={dashboardTarget.path}>
                        <LayoutDashboard className="h-4 w-4" aria-hidden="true" />
                        <span>Open {dashboardTarget.label}</span>
                        <ArrowRight className="h-4 w-4" aria-hidden="true" />
                      </Link>
                    </Button>
                  ) : null}
                  <Button asChild variant="outline" size="lg">
                    <Link to="/me">My Profile</Link>
                  </Button>
                </>
              )}
            </div>
          </div>

          <div className="lg:col-span-5">
            <div className="h-full rounded-md border border-border bg-surface-subtle p-5">
              <h2 className="text-sm font-semibold uppercase tracking-wide text-foreground">
                Supported Portal Capabilities
              </h2>
              <ul className="mt-3 space-y-2.5 text-sm text-foreground">
                <li className="flex items-start gap-2">
                  <CheckCircle2
                    className="mt-0.5 h-4 w-4 shrink-0 text-success"
                    aria-hidden="true"
                  />
                  <span>
                    Text submission with optional photo upload and map/GPS
                    coordinates
                  </span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircle2
                    className="mt-0.5 h-4 w-4 shrink-0 text-success"
                    aria-hidden="true"
                  />
                  <span>
                    AI-assisted department and priority prediction for triage
                    (subject to officer review)
                  </span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircle2
                    className="mt-0.5 h-4 w-4 shrink-0 text-success"
                    aria-hidden="true"
                  />
                  <span>
                    Role-based access for citizens, officers, department admins,
                    and super admins
                  </span>
                </li>
                <li className="flex items-start gap-2">
                  <CheckCircle2
                    className="mt-0.5 h-4 w-4 shrink-0 text-success"
                    aria-hidden="true"
                  />
                  <span>
                    Complaint status history and notification alerts on updates
                  </span>
                </li>
              </ul>

              <div className="mt-4 border-t border-border pt-3">
                <p className="text-xs font-medium text-muted-foreground">
                  Tracked Complaint Statuses
                </p>
                <div className="mt-2 flex flex-wrap gap-1.5">
                  <StatusBadge status="PENDING" />
                  <StatusBadge status="UNDER_REVIEW" />
                  <StatusBadge status="IN_PROGRESS" />
                  <StatusBadge status="RESOLVED" />
                  <StatusBadge status="REJECTED" />
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* How It Works */}
      <SectionPanel
        title="How the Grievance Workflow Operates"
        description="Step-by-step handling from complaint submission to status closure. AI classification supports triage and does not promise automatic resolution."
      >
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {workflowSteps.map((item) => {
            const IconComponent = item.icon;
            return (
              <div
                key={item.step}
                className="flex flex-col rounded-md border border-border bg-surface-subtle/50 p-4"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="inline-flex h-7 items-center rounded-sm bg-primary px-2 text-xs font-semibold text-primary-foreground">
                    Step {item.step}
                  </span>
                  <IconComponent
                    className="h-4 w-4 text-primary"
                    aria-hidden="true"
                  />
                </div>
                <h3 className="mt-3 text-base font-semibold text-foreground">
                  {item.title}
                </h3>
                <p className="mt-1.5 text-sm leading-6 text-muted-foreground">
                  {item.desc}
                </p>
              </div>
            );
          })}
        </div>
      </SectionPanel>

      {/* Citizen Services & Categories */}
      <div className="grid gap-6 lg:grid-cols-12">
        <SectionPanel
          className="lg:col-span-8"
          title="Available Citizen Services"
          description="Core capabilities available to registered citizen accounts."
          actions={
            <Button asChild variant="outline" size="sm">
              <Link to="/services">All Services</Link>
            </Button>
          }
        >
          <div className="grid gap-4 sm:grid-cols-2">
            {citizenServices.map((service) => {
              const IconComponent = service.icon;
              return (
                <div
                  key={service.title}
                  className="rounded-md border border-border bg-background p-4"
                >
                  <div className="flex items-center gap-2.5">
                    <div className="flex h-8 w-8 shrink-0 items-center justify-center rounded-sm border border-primary/20 bg-primary/10 text-primary">
                      <IconComponent className="h-4 w-4" aria-hidden="true" />
                    </div>
                    <h3 className="text-sm font-semibold text-foreground">
                      {service.title}
                    </h3>
                  </div>
                  <p className="mt-2 text-sm leading-6 text-muted-foreground">
                    {service.desc}
                  </p>
                </div>
              );
            })}
          </div>
        </SectionPanel>

        <SectionPanel
          className="lg:col-span-4"
          title="Complaint Categories"
          description="Issue classifications supported by the portal."
        >
          <div className="flex flex-wrap gap-2">
            {COMPLAINT_CATEGORY_OPTIONS.map((category) => (
              <CategoryLabel
                key={category.value}
                category={category.value}
                asBadge
              />
            ))}
          </div>
          <p className="mt-4 text-xs leading-5 text-muted-foreground">
            Department routing and priority indicators are generated during
            complaint analysis and reviewed by authorised staff.
          </p>
        </SectionPanel>
      </div>

      {/* Role-Based Portal Access */}
      <SectionPanel
        title="Portal Access by Role"
        description="Sign in through the portal role assigned to your account."
      >
        <div className="grid gap-4 md:grid-cols-3">
          {roleAccessCards.map((roleItem) => {
            const IconComponent = roleItem.icon;
            return (
              <div
                key={roleItem.title}
                className="flex flex-col justify-between rounded-md border border-border bg-background p-5"
              >
                <div>
                  <div className="flex items-center gap-3">
                    <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-md border border-border bg-surface-subtle text-primary">
                      <IconComponent className="h-4 w-4" aria-hidden="true" />
                    </div>
                    <h3 className="text-base font-semibold text-foreground">
                      {roleItem.title}
                    </h3>
                  </div>
                  <p className="mt-3 text-sm leading-6 text-muted-foreground">
                    {roleItem.desc}
                  </p>
                </div>

                <div className="mt-4 pt-3 border-t border-border">
                  {isAuthenticated ? (
                    <Button
                      asChild
                      variant="outline"
                      size="sm"
                      className="w-full"
                    >
                      <Link to={dashboardTarget?.path || "/me"}>
                        Go to Active Session
                      </Link>
                    </Button>
                  ) : (
                    <Button
                      asChild
                      variant="outline"
                      size="sm"
                      className="w-full justify-between"
                    >
                      <Link to={roleItem.href}>
                        <span>{roleItem.actionLabel}</span>
                        <ArrowRight className="h-4 w-4" aria-hidden="true" />
                      </Link>
                    </Button>
                  )}
                </div>
              </div>
            );
          })}
        </div>
      </SectionPanel>
    </PageContainer>
  );
}
