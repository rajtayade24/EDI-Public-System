import React, { useEffect, useMemo } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { AlertCircle, CheckCircle2, Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";

export default function OAuthSuccessPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const token = useMemo(() => searchParams.get("token"), [searchParams]);

  useEffect(() => {
    if (!token) return;

    localStorage.setItem("token", token);

    const timer = setTimeout(() => {
      navigate("/", { replace: true });
    }, 1200);

    return () => clearTimeout(timer);
  }, [token, navigate]);

  if (!token) {
    return (
      <div className="flex min-h-[60vh] items-center justify-center px-4 py-10">
        <Card className="w-full max-w-md rounded-lg border-border bg-card shadow-xs">
          <CardContent className="p-6 text-center sm:p-8">
            <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-md border border-destructive/25 bg-destructive/10 text-destructive">
              <AlertCircle className="h-6 w-6" aria-hidden="true" />
            </div>
            <h1 className="portal-heading-2">Login Failed</h1>
            <p className="mt-2 text-sm text-muted-foreground">
              Authentication details were not present in the callback URL.
            </p>
            <Button
              type="button"
              onClick={() => navigate("/login", { replace: true })}
              className="mt-6"
            >
              Back to Login
            </Button>
          </CardContent>
        </Card>
      </div>
    );
  }

  return (
    <div className="flex min-h-[60vh] items-center justify-center px-4 py-10">
      <Card className="w-full max-w-md rounded-lg border-border bg-card shadow-xs">
        <CardContent className="p-6 text-center sm:p-8">
          <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-md border border-success/25 bg-success/10 text-success">
            <CheckCircle2 className="h-6 w-6" aria-hidden="true" />
          </div>

          <h1 className="portal-heading-2">Login Successful</h1>
          <p className="mt-2 text-sm text-muted-foreground">
            Your session has been established. Redirecting you to the portal...
          </p>

          <div
            role="status"
            aria-live="polite"
            className="mt-6 flex items-center justify-center gap-2 text-sm text-foreground"
          >
            <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
            <span>Completing sign-in...</span>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
