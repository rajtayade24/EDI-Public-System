import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  AlertCircle,
  ArrowRight,
  Eye,
  EyeOff,
  Lock,
  Mail,
  Shield,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Alert, AlertDescription } from "@/components/ui/alert";
import RequiredLabel from "@/components/ui/RequiredLabel";
import {
  PageBreadcrumb,
  PageContainer,
  PageHeading,
  SectionPanel,
} from "@/components/common";

export default function SuperAdminLogin() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage("");

    try {
      const res = await fetch("/api/auth/super-admin/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      const data = await res.json();

      if (data.token) {
        localStorage.setItem("token", data.token);
        navigate("/super-admin/dashboard");
      } else {
        setMessage("Invalid credentials");
      }
    } catch (err) {
      console.error(err);
      setMessage(
        typeof err === "string"
          ? err
          : err?.message || "Unable to sign in. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <PageContainer className="space-y-6 py-8">
      <PageBreadcrumb
        items={[
          { label: "Home", to: "/" },
          { label: "System Administration Login" },
        ]}
      />

      <PageHeading
        sectionLabel="Restricted Access"
        title="Super Admin Login"
        description="Sign in with your system administrator credentials to manage departments, users, officers, complaints, and audit logs."
      />

      <div className="grid gap-6 lg:grid-cols-12">
        <div className="lg:col-span-5">
          <SectionPanel
            title="Administrative Scope"
            description="Capabilities available under Super Admin authorisation."
            icon={Shield}
          >
            <ul className="space-y-2.5 text-sm leading-6 text-muted-foreground">
              <li>• Manage platform user accounts and role assignments.</li>
              <li>• Configure departments and department officer rosters.</li>
              <li>• Inspect system-wide complaints, analytics, and audit logs.</li>
            </ul>
            <div className="mt-4 border-t border-border pt-3 text-xs text-muted-foreground">
              Looking for Citizen, Officer, or Department Admin login?{" "}
              <Link
                to="/login"
                className="font-medium text-primary underline-offset-4 hover:underline"
              >
                Go to standard portal login
              </Link>
              .
            </div>
          </SectionPanel>
        </div>

        <div className="lg:col-span-7">
          <SectionPanel
            title="Administrator Credentials"
            description="Enter your registered super-admin email and password."
          >
            <form onSubmit={handleLogin} className="space-y-4">
              <div className="space-y-1.5">
                <RequiredLabel htmlFor="email" required>
                  Email
                </RequiredLabel>
                <div className="relative">
                  <Mail
                    className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
                    aria-hidden="true"
                  />
                  <Input
                    id="email"
                    type="email"
                    placeholder="Enter admin email"
                    className="pl-9"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    autoComplete="username"
                    required
                  />
                </div>
              </div>

              <div className="space-y-1.5">
                <RequiredLabel htmlFor="password" required>
                  Password
                </RequiredLabel>
                <div className="relative">
                  <Lock
                    className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
                    aria-hidden="true"
                  />
                  <Input
                    id="password"
                    type={showPassword ? "text" : "password"}
                    placeholder="Enter password"
                    className="pl-9 pr-10"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    autoComplete="current-password"
                    required
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword((prev) => !prev)}
                    className="absolute right-2.5 top-2.5 rounded-sm p-0.5 text-muted-foreground transition-colors hover:text-foreground"
                    aria-label={
                      showPassword ? "Hide password" : "Show password"
                    }
                  >
                    {showPassword ? (
                      <EyeOff className="h-4 w-4" aria-hidden="true" />
                    ) : (
                      <Eye className="h-4 w-4" aria-hidden="true" />
                    )}
                  </button>
                </div>
              </div>

              {message ? (
                <Alert variant="destructive" aria-live="polite">
                  <AlertCircle className="h-4 w-4" aria-hidden="true" />
                  <AlertDescription>{message}</AlertDescription>
                </Alert>
              ) : null}

              <Button
                type="submit"
                size="lg"
                className="w-full"
                disabled={loading}
              >
                <span>{loading ? "Signing in..." : "Login"}</span>
                {!loading && (
                  <ArrowRight className="h-4 w-4" aria-hidden="true" />
                )}
              </Button>
            </form>
          </SectionPanel>
        </div>
      </div>
    </PageContainer>
  );
}
