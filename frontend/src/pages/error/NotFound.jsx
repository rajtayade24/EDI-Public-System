import React from "react";
import { ArrowLeft, AlertTriangle, Home } from "lucide-react";
import { useNavigate } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import useAuthStore from "@/store/useAuthStore";

const ROLE_DASHBOARD_MAP = {
  CITIZEN: "/citizen/dashboard",
  OFFICER: "/officer/dashboard",
  DEPARTMENT_ADMIN: "/admin/dashboard",
  SUPER_ADMIN: "/super-admin/dashboard",
};

export default function NotFound() {
  const navigate = useNavigate();
  const userRole = (useAuthStore((s) => s.user?.role) || "").toUpperCase();

  const navigateToPath = () => {
    navigate(ROLE_DASHBOARD_MAP[userRole] || "/");
  };

  return (
    <main
      id="main-content"
      tabIndex={-1}
      className="flex min-h-screen items-center justify-center bg-background px-4 py-10 text-foreground focus:outline-none"
    >
      <Card className="w-full max-w-md rounded-lg border border-border bg-card shadow-sm">
        <CardContent className="p-6 text-center sm:p-8">
          <div className="mx-auto mb-5 flex h-14 w-14 items-center justify-center rounded-md border border-destructive/25 bg-destructive/10 text-destructive">
            <AlertTriangle className="h-6 w-6" aria-hidden="true" />
          </div>

          <p className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
            Error 404
          </p>
          <h1 className="portal-heading-1 mt-1">Page Not Found</h1>

          <p className="mt-3 text-sm leading-6 text-muted-foreground">
            The requested route does not exist or may have been moved. Verify
            the address or return to your portal workspace.
          </p>

          <div className="mt-6 flex flex-col gap-3 sm:flex-row sm:justify-center">
            <Button type="button" onClick={navigateToPath}>
              <Home className="h-4 w-4" aria-hidden="true" />
              <span>{ROLE_DASHBOARD_MAP[userRole] ? "Go to Dashboard" : "Go Home"}</span>
            </Button>

            <Button type="button" variant="outline" onClick={() => navigate(-1)}>
              <ArrowLeft className="h-4 w-4" aria-hidden="true" />
              <span>Go Back</span>
            </Button>
          </div>
        </CardContent>
      </Card>
    </main>
  );
}
