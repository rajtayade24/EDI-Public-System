import React from "react";
import { AlertCircle, Eye, EyeOff, Lock, LogIn, User } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Alert, AlertDescription } from "@/components/ui/alert";
import SectionTitle from "./SectionTitle";

export default function LoginForm({
  login,
  handleLoginChange,
  loginPasswordVisible,
  setLoginPasswordVisible,
  submitLogin,
  loading,
  message,
}) {
  return (
    <form onSubmit={submitLogin} className="space-y-4">
      <SectionTitle
        icon={LogIn}
        title="Login to your account"
        description="Use your email or mobile number to sign in."
      />

      <div className="space-y-1.5">
        <Label htmlFor="credential" className="text-sm font-medium text-foreground">
          Email or Mobile
        </Label>
        <div className="relative">
          <User
            className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
            aria-hidden="true"
          />
          <Input
            id="credential"
            name="credential"
            value={login.credential}
            onChange={handleLoginChange}
            placeholder="Enter email or mobile"
            className="pl-9"
          />
        </div>
      </div>

      <div className="space-y-1.5">
        <Label htmlFor="loginPassword" className="text-sm font-medium text-foreground">
          Password
        </Label>
        <div className="relative">
          <Lock
            className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
            aria-hidden="true"
          />
          <Input
            id="loginPassword"
            name="password"
            type={loginPasswordVisible ? "text" : "password"}
            value={login.password}
            onChange={handleLoginChange}
            placeholder="Enter password"
            className="pl-9 pr-10"
          />
          <button
            type="button"
            onClick={() => setLoginPasswordVisible((prev) => !prev)}
            className="absolute right-2.5 top-2.5 rounded-sm p-0.5 text-muted-foreground transition-colors hover:text-foreground"
            aria-label="Toggle login password visibility"
          >
            {loginPasswordVisible ? (
              <EyeOff className="h-4 w-4" aria-hidden="true" />
            ) : (
              <Eye className="h-4 w-4" aria-hidden="true" />
            )}
          </button>
        </div>
      </div>

      <div className="flex flex-wrap items-center justify-between gap-3 text-sm">
        <label className="flex items-center gap-2 text-muted-foreground">
          <input
            type="checkbox"
            name="rememberMe"
            checked={login.rememberMe}
            onChange={handleLoginChange}
            className="h-4 w-4 rounded-sm border-input accent-primary"
          />
          <span>Remember me</span>
        </label>
        <span className="text-xs text-muted-foreground">
          Self-service password reset is not configured.
        </span>
      </div>

      {message ? (
        <Alert variant="destructive" aria-live="polite">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertDescription>{message}</AlertDescription>
        </Alert>
      ) : null}

      <Button type="submit" size="lg" className="w-full" disabled={loading}>
        <LogIn className="h-4 w-4" aria-hidden="true" />
        <span>{loading ? "Signing in..." : "Login"}</span>
      </Button>
    </form>
  );
}
