import React from "react";
import { Link } from "react-router-dom";
import { ShieldCheck } from "lucide-react";
import useAuthStore from "@/store/useAuthStore";

const Footer = () => {
  const { isAuthenticated, user } = useAuthStore();
  const role = (user?.role || "").toUpperCase();
  const canFileComplaint = !isAuthenticated || role === "CITIZEN";

  return (
    <footer className="border-t-4 border-saffron bg-primary text-primary-foreground">
      <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        <div className="grid gap-8 md:grid-cols-2 lg:grid-cols-4">
          {/* Identity */}
          <div className="space-y-3 lg:col-span-2">
            <div className="flex items-center gap-2.5">
              <div className="flex h-9 w-9 items-center justify-center rounded-md border border-primary-foreground/20 bg-primary-foreground/10">
                <ShieldCheck className="h-5 w-5" aria-hidden="true" />
              </div>
              <div>
                <p className="text-base font-bold tracking-tight">
                  Public Service Portal
                </p>
                <p className="text-xs text-primary-foreground/80">
                  Citizen Grievance Registration &amp; Tracking System
                </p>
              </div>
            </div>

            <p className="max-w-lg text-sm leading-6 text-primary-foreground/85">
              A digital platform for citizens to submit public-service
              complaints, attach supporting media and location details, and track
              resolution progress across department workflows.
            </p>
            <p className="text-xs leading-5 text-primary-foreground/70">
              Note: This portal is an independent software application and is not
              an official government website.
            </p>
          </div>

          {/* Portal Links */}
          <div>
            <h2 className="mb-3 text-sm font-semibold uppercase tracking-wider text-primary-foreground">
              Portal Navigation
            </h2>
            <ul className="space-y-2.5 text-sm text-primary-foreground/85">
              <li>
                <Link to="/" className="hover:text-white hover:underline">
                  Home
                </Link>
              </li>
              <li>
                <Link to="/services" className="hover:text-white hover:underline">
                  Services
                </Link>
              </li>
              <li>
                <Link to="/about" className="hover:text-white hover:underline">
                  About
                </Link>
              </li>
              {canFileComplaint ? (
                <li>
                  <Link
                    to="/complaint"
                    className="hover:text-white hover:underline"
                  >
                    Register Complaint
                  </Link>
                </li>
              ) : null}
              {!isAuthenticated ? (
                <li>
                  <Link to="/login" className="hover:text-white hover:underline">
                    Login &amp; Registration
                  </Link>
                </li>
              ) : null}
              <li>
                <Link
                  to="/super-admin/login"
                  className="hover:text-white hover:underline"
                >
                  System Administration Login
                </Link>
              </li>
            </ul>
          </div>

          {/* Support & Policies Disclosure */}
          <div>
            <h2 className="mb-3 text-sm font-semibold uppercase tracking-wider text-primary-foreground">
              Support &amp; Policies
            </h2>
            <p className="text-sm leading-6 text-primary-foreground/85">
              Helpline numbers, department contact directories, and formal
              privacy/terms pages are not configured in this deployment.
            </p>
            <p className="mt-2.5 text-xs leading-5 text-primary-foreground/75">
              Registered users can review complaint status updates and
              notifications directly within their portal dashboard.
            </p>
          </div>
        </div>

        {/* Bottom bar */}
        <div className="mt-8 border-t border-primary-foreground/20 pt-5">
          <div className="flex flex-col gap-2 text-xs text-primary-foreground/80 sm:flex-row sm:items-center sm:justify-between">
            <p>© 2026 Public Service Portal. All rights reserved.</p>
            <p>
              Built for accessible, structured public grievance tracking across
              desktop and mobile viewports.
            </p>
          </div>
        </div>
      </div>
    </footer>
  );
};

export default Footer;
