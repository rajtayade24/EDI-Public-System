import React from "react";
import {
  AlertCircle,
  ArrowLeft,
  BadgeCheck,
  CheckCircle2,
  Clock3,
  Mail,
  Phone,
  RefreshCw,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Alert, AlertDescription } from "@/components/ui/alert";
import SectionTitle from "./SectionTitle";
import OTPInput from "./OTPInput";

export default function SignupOtpStep({
  otpInfo,
  setOtpInfo,
  signup,
  submitVerifyOtp,
  resendOtp,
  loading,
  message,
  setSignupStep,
}) {
  return (
    <form onSubmit={submitVerifyOtp} className="space-y-5">
      <SectionTitle
        icon={BadgeCheck}
        title="Verify your account"
        description="Enter the OTP sent to your email and mobile number."
      />

      <div className="space-y-2.5 rounded-md border border-border bg-surface-subtle/60 p-4">
        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <Mail className="h-4 w-4 shrink-0" aria-hidden="true" />
          <span>OTP sent to: {otpInfo.emailMasked || signup.email}</span>
        </div>
        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <Phone className="h-4 w-4 shrink-0" aria-hidden="true" />
          <span>OTP sent to: {otpInfo.mobileMasked || signup.mobile}</span>
        </div>
        {otpInfo.expiresAt ? (
          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <Clock3 className="h-4 w-4 shrink-0" aria-hidden="true" />
            <span>Expires at: {String(otpInfo.expiresAt)}</span>
          </div>
        ) : null}
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <OTPInput
          value={otpInfo.emailOtp}
          onChange={(e) =>
            setOtpInfo((prev) => ({
              ...prev,
              emailOtp: e.target.value.replace(/\D/g, ""),
            }))
          }
          label="Email OTP"
          placeholder="Enter email OTP"
          icon={Mail}
        />
        <OTPInput
          value={otpInfo.mobileOtp}
          onChange={(e) =>
            setOtpInfo((prev) => ({
              ...prev,
              mobileOtp: e.target.value.replace(/\D/g, ""),
            }))
          }
          label="Mobile OTP"
          placeholder="Enter mobile OTP"
          icon={Phone}
        />
      </div>

      {message ? (
        <Alert variant="destructive" aria-live="polite">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertDescription>{message}</AlertDescription>
        </Alert>
      ) : null}

      <div className="flex flex-col gap-3 sm:flex-row">
        <Button
          type="button"
          variant="outline"
          className="w-full"
          onClick={() => setSignupStep(1)}
          disabled={loading}
        >
          <ArrowLeft className="h-4 w-4" aria-hidden="true" />
          <span>Back</span>
        </Button>
        <Button
          type="button"
          variant="secondary"
          className="w-full"
          onClick={resendOtp}
          disabled={loading}
        >
          <RefreshCw className="h-4 w-4" aria-hidden="true" />
          <span>{loading ? "Resending..." : "Resend OTP"}</span>
        </Button>
        <Button type="submit" className="w-full" disabled={loading}>
          <CheckCircle2 className="h-4 w-4" aria-hidden="true" />
          <span>{loading ? "Verifying..." : "Verify & Activate"}</span>
        </Button>
      </div>
    </form>
  );
}
