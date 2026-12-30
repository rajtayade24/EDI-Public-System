import React from "react";
import { AlertCircle, ArrowRight, Home, Mail, Phone, User, UserPlus } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Alert, AlertDescription } from "@/components/ui/alert";
import SectionTitle from "./SectionTitle";
import PasswordField from "./PasswordField";

export default function SignupStepOne({
  signup,
  handleSignupChange,
  signupPasswordVisible,
  setSignupPasswordVisible,
  signupConfirmVisible,
  setSignupConfirmVisible,
  submitSignupStart,
  loading,
  message,
}) {
  return (
    <form onSubmit={submitSignupStart} className="space-y-5">
      <SectionTitle
        icon={UserPlus}
        title="Create your citizen account"
        description="Enter your personal details and address to register."
      />

      <div className="grid gap-4 md:grid-cols-3">
        <div className="space-y-1.5">
          <Label htmlFor="firstName">First Name</Label>
          <div className="relative">
            <User
              className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
              aria-hidden="true"
            />
            <Input
              id="firstName"
              name="firstName"
              value={signup.firstName}
              onChange={handleSignupChange}
              placeholder="First name"
              className="pl-9"
              required
            />
          </div>
        </div>

        <div className="space-y-1.5">
          <Label htmlFor="middleName">Middle Name</Label>
          <Input
            id="middleName"
            name="middleName"
            value={signup.middleName}
            onChange={handleSignupChange}
            placeholder="Optional"
          />
        </div>

        <div className="space-y-1.5">
          <Label htmlFor="lastName">Last Name</Label>
          <Input
            id="lastName"
            name="lastName"
            value={signup.lastName}
            onChange={handleSignupChange}
            placeholder="Last name"
            required
          />
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <div className="space-y-1.5">
          <Label htmlFor="signupEmail">Email Address</Label>
          <div className="relative">
            <Mail
              className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
              aria-hidden="true"
            />
            <Input
              id="signupEmail"
              name="email"
              type="email"
              value={signup.email}
              onChange={handleSignupChange}
              placeholder="name@example.com"
              className="pl-9"
              required
            />
          </div>
        </div>

        <div className="space-y-1.5">
          <Label htmlFor="mobile">Mobile Number</Label>
          <div className="relative">
            <Phone
              className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
              aria-hidden="true"
            />
            <Input
              id="mobile"
              name="mobile"
              value={signup.mobile}
              onChange={handleSignupChange}
              placeholder="10-digit mobile number"
              className="pl-9"
              required
            />
          </div>
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <PasswordField
          id="signupPassword"
          name="password"
          label="Password"
          value={signup.password}
          onChange={handleSignupChange}
          placeholder="Create a password"
          showPassword={signupPasswordVisible}
          setShowPassword={setSignupPasswordVisible}
        />
        <PasswordField
          id="confirmPassword"
          name="confirmPassword"
          label="Confirm Password"
          value={signup.confirmPassword}
          onChange={handleSignupChange}
          placeholder="Re-enter password"
          showPassword={signupConfirmVisible}
          setShowPassword={setSignupConfirmVisible}
        />
      </div>

      <div className="rounded-md border border-border bg-surface-subtle/60 p-4">
        <div className="mb-3 flex items-center gap-2">
          <Home className="h-4 w-4 text-primary" aria-hidden="true" />
          <h4 className="text-sm font-semibold text-foreground">Address Details</h4>
        </div>

        <div className="grid gap-4 md:grid-cols-2">
          <div className="space-y-1.5 md:col-span-2">
            <Label htmlFor="line1">Address Line 1</Label>
            <Input
              id="line1"
              name="line1"
              value={signup.line1}
              onChange={handleSignupChange}
              placeholder="Flat / House No / Street"
              required
            />
          </div>

          <div className="space-y-1.5 md:col-span-2">
            <Label htmlFor="line2">Address Line 2</Label>
            <Input
              id="line2"
              name="line2"
              value={signup.line2}
              onChange={handleSignupChange}
              placeholder="Area / Landmark"
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="city">City</Label>
            <Input
              id="city"
              name="city"
              value={signup.city}
              onChange={handleSignupChange}
              placeholder="City or town"
              required
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="state">State</Label>
            <Input
              id="state"
              name="state"
              value={signup.state}
              onChange={handleSignupChange}
              placeholder="State"
              required
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="pincode">Pincode</Label>
            <Input
              id="pincode"
              name="pincode"
              value={signup.pincode}
              onChange={handleSignupChange}
              placeholder="6-digit pincode"
              required
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="country">Country</Label>
            <Input
              id="country"
              name="country"
              value={signup.country}
              onChange={handleSignupChange}
              placeholder="INDIA"
              required
            />
          </div>
        </div>
      </div>

      {message ? (
        <Alert variant="destructive" aria-live="polite">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertDescription>{message}</AlertDescription>
        </Alert>
      ) : null}

      <Button type="submit" size="lg" className="w-full" disabled={loading}>
        <ArrowRight className="h-4 w-4" aria-hidden="true" />
        <span>{loading ? "Sending OTP..." : "Continue to OTP Verification"}</span>
      </Button>
    </form>
  );
}
