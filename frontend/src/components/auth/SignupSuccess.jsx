import React from "react";
import { CheckCircle2 } from "lucide-react";
import { Button } from "@/components/ui/button";

export default function SignupSuccess({
  setSignupStep,
  setSignup,
  initialSignup,
  setOtpInfo,
}) {
  return (
    <div className="space-y-5 rounded-md border border-border bg-surface-subtle/50 p-6 text-center">
      <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-md border border-success/25 bg-success/10 text-success">
        <CheckCircle2 className="h-7 w-7" aria-hidden="true" />
      </div>
      <div className="space-y-1.5">
        <h3 className="text-lg font-semibold text-foreground">
          Account verified
        </h3>
        <p className="text-sm text-muted-foreground">
          Your email and mobile number are verified. You can now sign in.
        </p>
      </div>

      <Button
        size="lg"
        className="w-full"
        onClick={() => {
          setSignupStep(1);
          setSignup(initialSignup);
          setOtpInfo({
            emailOtp: "",
            mobileOtp: "",
            signupSessionId: "",
            expiresAt: null,
            emailMasked: "",
            mobileMasked: "",
          });
        }}
      >
        Go to Signup Again
      </Button>
    </div>
  );
}
