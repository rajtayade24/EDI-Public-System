import React from "react";
import { Link } from "react-router-dom";
import {
  ArrowRight,
  Building2,
  Lock,
  LogIn,
  Shield,
  ShieldCheck,
  User,
  UserPlus,
} from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";

const ROLE_SUMMARIES = [
  {
    title: "Citizen",
    description:
      "Register grievances with supporting images or location details and track status updates.",
    icon: User,
    to: "/login",
  },
  {
    title: "Department Officer",
    description:
      "Review assigned complaints, post resolution remarks, and attach field updates.",
    icon: Building2,
    to: "/login",
  },
  {
    title: "System & Department Admin",
    description:
      "Monitor department rosters, grievance analytics, and audit logs according to role access.",
    icon: Shield,
    to: "/super-admin/login",
  },
];

export default function Unauthenticated() {
  return (
    <div className="flex min-h-screen flex-col bg-background text-foreground">
      <header className="border-b border-border bg-card">
        <div className="portal-container flex items-center justify-between gap-4 py-3.5">
          <Link to="/" className="flex min-w-0 items-center gap-3 rounded-sm">
            <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-primary/20 bg-primary text-primary-foreground">
              <ShieldCheck className="h-5 w-5" aria-hidden="true" />
            </div>
            <div className="min-w-0">
              <p className="truncate text-base font-bold tracking-tight text-foreground sm:text-lg">
                Public Service Portal
              </p>
              <p className="truncate text-xs text-muted-foreground">
                Citizen Grievance Registration &amp; Tracking
              </p>
            </div>
          </Link>

          <Button asChild variant="outline" size="sm">
            <Link to="/login">
              <LogIn className="h-4 w-4" aria-hidden="true" />
              <span>Login</span>
            </Link>
          </Button>
        </div>
      </header>

      <main
        id="main-content"
        tabIndex={-1}
        className="portal-container flex-1 py-10 focus:outline-none sm:py-12"
      >
        <div className="mx-auto max-w-3xl text-center">
          <Badge variant="warning">Session Required</Badge>

          <div className="mx-auto mt-4 flex h-14 w-14 items-center justify-center rounded-md border border-border bg-card text-primary">
            <Lock className="h-6 w-6" aria-hidden="true" />
          </div>

          <h1 className="portal-heading-1 mt-4">Authentication Required</h1>
          <p className="mx-auto mt-3 max-w-2xl text-sm leading-6 text-muted-foreground sm:text-base">
            Sign in with your registered account to access complaint submission,
            status tracking, notifications, or staff dashboards.
          </p>

          <div className="mt-6 flex flex-col items-center justify-center gap-3 sm:flex-row">
            <Button asChild>
              <Link to="/login">
                <LogIn className="h-4 w-4" aria-hidden="true" />
                <span>Sign In</span>
              </Link>
            </Button>
            <Button asChild variant="outline">
              <Link to="/login?mode=signup">
                <UserPlus className="h-4 w-4" aria-hidden="true" />
                <span>Citizen Registration</span>
              </Link>
            </Button>
          </div>
        </div>

        <div className="mt-10 grid gap-4 md:grid-cols-3">
          {ROLE_SUMMARIES.map((role) => {
            const IconComponent = role.icon;
            return (
              <Card
                key={role.title}
                className="flex h-full flex-col rounded-lg border-border bg-card shadow-xs"
              >
                <CardContent className="flex flex-1 flex-col justify-between gap-4 p-5">
                  <div>
                    <div className="flex items-center gap-3">
                      <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-md border border-primary/15 bg-primary/10 text-primary">
                        <IconComponent className="h-5 w-5" aria-hidden="true" />
                      </div>
                      <div>
                        <p className="text-xs font-medium uppercase tracking-wide text-muted-foreground">
                          Portal Role
                        </p>
                        <h2 className="text-base font-semibold text-foreground">
                          {role.title}
                        </h2>
                      </div>
                    </div>

                    <p className="mt-3 text-sm leading-6 text-muted-foreground">
                      {role.description}
                    </p>
                  </div>

                  <Button asChild variant="outline" className="w-full">
                    <Link to={role.to}>
                      <span>Continue to Login</span>
                      <ArrowRight className="h-4 w-4" aria-hidden="true" />
                    </Link>
                  </Button>
                </CardContent>
              </Card>
            );
          })}
        </div>
      </main>
    </div>
  );
}
