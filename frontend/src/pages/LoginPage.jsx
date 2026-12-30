import React, { useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import {
  AlertCircle,
  Eye,
  EyeOff,
  Home,
  Lock,
  LogIn,
  Mail,
  Phone,
  ShieldCheck,
  User,
  UserPlus,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Alert, AlertDescription } from "@/components/ui/alert";
import RequiredLabel from "@/components/ui/RequiredLabel";
import {
  PageBreadcrumb,
  PageContainer,
  PageHeading,
  SectionPanel,
} from "@/components/common";
import useAuthStore from "@/store/useAuthStore";
import { toast } from "sonner";
import { cn } from "@/lib/utils";

const initialSignup = {
  firstName: "",
  middleName: "",
  lastName: "",
  email: "",
  mobile: "",
  password: "",
  confirmPassword: "",
  line1: "",
  line2: "",
  city: "",
  state: "",
  pincode: "",
  country: "INDIA",
};

const initialLogin = {
  credential: "",
  password: "",
  rememberMe: false,
};

const roleConfig = {
  citizen: {
    title: "Citizen Account Access",
    subtitle: "Sign in to register complaints and track complaint status.",
    showSignup: true,
    badge: "Citizen",
  },
  officer: {
    title: "Department Officer Sign In",
    subtitle: "Sign in to review assigned complaints and record status updates.",
    showSignup: false,
    badge: "Officer",
  },
  admin: {
    title: "Department Admin Sign In",
    subtitle: "Sign in to manage department complaints, officers, and analytics.",
    showSignup: false,
    badge: "Department Admin",
  },
};

function PasswordInput({
  id,
  name,
  label,
  value,
  onChange,
  placeholder,
  showPassword,
  setShowPassword,
  required = false,
  error,
}) {
  return (
    <div className="space-y-1.5">
      <RequiredLabel htmlFor={id} required={required}>
        {label}
      </RequiredLabel>
      <div className="relative">
        <Lock
          className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
          aria-hidden="true"
        />
        <Input
          id={id}
          name={name}
          type={showPassword ? "text" : "password"}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          className="pl-9 pr-10"
          aria-invalid={Boolean(error)}
          aria-describedby={error ? `${id}-error` : undefined}
          required={required}
        />
        <button
          type="button"
          onClick={() => setShowPassword((prev) => !prev)}
          className="absolute right-2.5 top-2.5 rounded-sm p-0.5 text-muted-foreground transition-colors hover:text-foreground"
          aria-label={showPassword ? `Hide ${label}` : `Show ${label}`}
        >
          {showPassword ? (
            <EyeOff className="h-4 w-4" aria-hidden="true" />
          ) : (
            <Eye className="h-4 w-4" aria-hidden="true" />
          )}
        </button>
      </div>
      {error ? (
        <p
          id={`${id}-error`}
          role="alert"
          className="text-xs font-medium text-destructive"
        >
          {error}
        </p>
      ) : null}
    </div>
  );
}

export default function LoginPage() {
  const postSignup = useAuthStore((s) => s.postSignup);
  const postLogin = useAuthStore((s) => s.postLogin);

  const [signup, setSignup] = useState(initialSignup);
  const [login, setLogin] = useState(initialLogin);
  const [signupPasswordVisible, setSignupPasswordVisible] = useState(false);
  const [signupConfirmVisible, setSignupConfirmVisible] = useState(false);
  const [loginPasswordVisible, setLoginPasswordVisible] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [confirmPasswordError, setConfirmPasswordError] = useState("");

  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const role = searchParams.get("role") || "citizen";
  const currentRole = roleConfig[role] || roleConfig.citizen;

  const handleSignupChange = (e) => {
    const { name, value } = e.target;
    setSignup((prev) => ({ ...prev, [name]: value }));
    if (name === "password" || name === "confirmPassword") {
      setConfirmPasswordError("");
    }
  };

  const handleLoginChange = (e) => {
    const { name, type, checked, value } = e.target;
    setLogin((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const submitSignup = async (e) => {
    e.preventDefault();
    setMessage("");
    setConfirmPasswordError("");

    if (signup.password !== signup.confirmPassword) {
      setConfirmPasswordError("Passwords do not match.");
      setMessage("Passwords do not match.");
      return;
    }

    setLoading(true);
    try {
      const payload = {
        firstName: signup.firstName,
        middleName: signup.middleName,
        lastName: signup.lastName,
        email: signup.email,
        mobile: signup.mobile,
        password: signup.password,
        addresses: [
          {
            line1: signup.line1,
            line2: signup.line2,
            city: signup.city,
            state: signup.state,
            pincode: signup.pincode,
            country: signup.country,
          },
        ],
      };

      await postSignup(payload);
      toast.success("Signup successful");
      setSignup(initialSignup);
    } catch (error) {
      console.error(error);
      setMessage(
        typeof error === "string"
          ? error
          : error?.message || "Signup failed. Please try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const submitLogin = async (e) => {
    e.preventDefault();
    setMessage("");
    setLoading(true);

    try {
      const payload = {
        identifier: login.credential,
        password: login.password,
      };

      await postLogin(payload);
      toast.success("Login successful");
      setLogin(initialLogin);

      const user = useAuthStore.getState().user;
      if (user?.role === "CITIZEN") navigate("/citizen/dashboard");
      else if (user?.role === "OFFICER") navigate("/officer/dashboard");
      else if (user?.role === "DEPARTMENT_ADMIN") navigate("/admin/dashboard");
      else if (user?.role === "SUPER_ADMIN") navigate("/super-admin/dashboard");
    } catch (err) {
      console.error(err);
      setMessage(
        typeof err === "string"
          ? err
          : err?.message || "Login failed. Please check your credentials."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <PageContainer className="space-y-6 py-8">
      <PageBreadcrumb items={[{ label: "Home", to: "/" }, { label: "Login" }]} />

      <PageHeading
        sectionLabel="Account Authentication"
        title={currentRole.title}
        description={currentRole.subtitle}
      />

      <div className="grid gap-6 lg:grid-cols-12">
        {/* Left Guidance Panel */}
        <div className="space-y-4 lg:col-span-4">
          <SectionPanel
            title="Select Portal Role"
            description="Choose the access type matching your account."
            icon={ShieldCheck}
          >
            <div className="space-y-2">
              {[
                { key: "citizen", label: "Citizen Account" },
                { key: "officer", label: "Department Officer" },
                { key: "admin", label: "Department Admin" },
              ].map((item) => {
                const active = role === item.key || (!roleConfig[role] && item.key === "citizen");
                return (
                  <Link
                    key={item.key}
                    to={`/login?role=${item.key}`}
                    onClick={() => {
                      setMessage("");
                      setConfirmPasswordError("");
                    }}
                    className={cn(
                      "flex items-center justify-between rounded-md border px-3.5 py-2.5 text-sm font-medium transition-colors",
                      active
                        ? "border-primary bg-accent text-primary"
                        : "border-border bg-background text-foreground hover:bg-muted"
                    )}
                  >
                    <span>{item.label}</span>
                    {active ? (
                      <span className="text-xs font-semibold">Selected</span>
                    ) : null}
                  </Link>
                );
              })}
            </div>

            <div className="mt-4 border-t border-border pt-3 text-xs leading-5 text-muted-foreground">
              <p>
                New citizen accounts can be registered under the{" "}
                <strong className="text-foreground">Register</strong> tab. Staff
                and officer accounts are provisioned by administrators.
              </p>
              <p className="mt-2">
                System administrators can sign in via{" "}
                <Link
                  to="/super-admin/login"
                  className="font-medium text-primary underline-offset-4 hover:underline"
                >
                  System Administration Login
                </Link>
                .
              </p>
            </div>
          </SectionPanel>
        </div>

        {/* Right Form Panel */}
        <div className="lg:col-span-8">
          <SectionPanel
            title={currentRole.showSignup ? "Sign In or Register" : "Account Sign In"}
            description="All required fields are marked with an asterisk (*)."
          >
            <Tabs defaultValue="login" className="w-full">
              <TabsList
                className={cn(
                  "grid h-10 w-full rounded-md bg-muted p-1",
                  currentRole.showSignup ? "grid-cols-2" : "grid-cols-1"
                )}
              >
                <TabsTrigger value="login" className="rounded-sm text-sm">
                  Login
                </TabsTrigger>

                {currentRole.showSignup && (
                  <TabsTrigger value="signup" className="rounded-sm text-sm">
                    Register
                  </TabsTrigger>
                )}
              </TabsList>

              <TabsContent value="login" className="mt-5">
                <form onSubmit={submitLogin} className="space-y-4">
                  <div className="space-y-1.5">
                    <RequiredLabel htmlFor="credential" required>
                      Email or Mobile
                    </RequiredLabel>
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
                        placeholder="Enter registered email or mobile number"
                        className="pl-9"
                        autoComplete="username"
                        required
                      />
                    </div>
                  </div>

                  <div className="space-y-1.5">
                    <RequiredLabel htmlFor="loginPassword" required>
                      Password
                    </RequiredLabel>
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
                        placeholder="Enter your password"
                        className="pl-9 pr-10"
                        autoComplete="current-password"
                        required
                      />
                      <button
                        type="button"
                        onClick={() =>
                          setLoginPasswordVisible((prev) => !prev)
                        }
                        className="absolute right-2.5 top-2.5 rounded-sm p-0.5 text-muted-foreground transition-colors hover:text-foreground"
                        aria-label={
                          loginPasswordVisible
                            ? "Hide login password"
                            : "Show login password"
                        }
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

                  <Button
                    type="submit"
                    size="lg"
                    className="w-full"
                    disabled={loading}
                  >
                    <LogIn className="h-4 w-4" aria-hidden="true" />
                    <span>{loading ? "Signing in..." : "Login"}</span>
                  </Button>
                </form>
              </TabsContent>

              {currentRole.showSignup && (
                <TabsContent value="signup" className="mt-5">
                  <form onSubmit={submitSignup} className="space-y-5">
                    <div className="grid gap-4 md:grid-cols-3">
                      <div className="space-y-1.5">
                        <RequiredLabel htmlFor="firstName" required>
                          First Name
                        </RequiredLabel>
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
                            autoComplete="given-name"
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
                          placeholder="Middle name (optional)"
                          autoComplete="additional-name"
                        />
                      </div>

                      <div className="space-y-1.5">
                        <RequiredLabel htmlFor="lastName" required>
                          Last Name
                        </RequiredLabel>
                        <Input
                          id="lastName"
                          name="lastName"
                          value={signup.lastName}
                          onChange={handleSignupChange}
                          placeholder="Last name"
                          autoComplete="family-name"
                          required
                        />
                      </div>
                    </div>

                    <div className="grid gap-4 md:grid-cols-2">
                      <div className="space-y-1.5">
                        <RequiredLabel htmlFor="signupEmail" required>
                          Email Address
                        </RequiredLabel>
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
                            autoComplete="email"
                            required
                          />
                        </div>
                      </div>

                      <div className="space-y-1.5">
                        <RequiredLabel htmlFor="mobile" required>
                          Mobile Number
                        </RequiredLabel>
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
                            autoComplete="tel"
                            required
                          />
                        </div>
                      </div>
                    </div>

                    <div className="grid gap-4 md:grid-cols-2">
                      <PasswordInput
                        id="signupPassword"
                        name="password"
                        label="Password"
                        value={signup.password}
                        onChange={handleSignupChange}
                        placeholder="Create a strong password"
                        showPassword={signupPasswordVisible}
                        setShowPassword={setSignupPasswordVisible}
                        required
                      />
                      <PasswordInput
                        id="confirmPassword"
                        name="confirmPassword"
                        label="Confirm Password"
                        value={signup.confirmPassword}
                        onChange={handleSignupChange}
                        placeholder="Re-enter your password"
                        showPassword={signupConfirmVisible}
                        setShowPassword={setSignupConfirmVisible}
                        error={confirmPasswordError}
                        required
                      />
                    </div>

                    <div className="rounded-md border border-border bg-surface-subtle/60 p-4">
                      <div className="mb-3 flex items-center gap-2">
                        <Home
                          className="h-4 w-4 text-primary"
                          aria-hidden="true"
                        />
                        <h3 className="text-sm font-semibold text-foreground">
                          Address Details
                        </h3>
                      </div>

                      <div className="grid gap-4 md:grid-cols-2">
                        <div className="space-y-1.5 md:col-span-2">
                          <RequiredLabel htmlFor="line1" required>
                            Address Line 1
                          </RequiredLabel>
                          <Input
                            id="line1"
                            name="line1"
                            value={signup.line1}
                            onChange={handleSignupChange}
                            placeholder="House number, street, or locality"
                            autoComplete="address-line1"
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
                            placeholder="Area or landmark (optional)"
                            autoComplete="address-line2"
                          />
                        </div>

                        <div className="space-y-1.5">
                          <RequiredLabel htmlFor="city" required>
                            City
                          </RequiredLabel>
                          <Input
                            id="city"
                            name="city"
                            value={signup.city}
                            onChange={handleSignupChange}
                            placeholder="City or town"
                            autoComplete="address-level2"
                            required
                          />
                        </div>

                        <div className="space-y-1.5">
                          <RequiredLabel htmlFor="state" required>
                            State
                          </RequiredLabel>
                          <Input
                            id="state"
                            name="state"
                            value={signup.state}
                            onChange={handleSignupChange}
                            placeholder="State"
                            autoComplete="address-level1"
                            required
                          />
                        </div>

                        <div className="space-y-1.5">
                          <RequiredLabel htmlFor="pincode" required>
                            Pincode
                          </RequiredLabel>
                          <Input
                            id="pincode"
                            name="pincode"
                            value={signup.pincode}
                            onChange={handleSignupChange}
                            placeholder="6-digit pincode"
                            autoComplete="postal-code"
                            required
                          />
                        </div>

                        <div className="space-y-1.5">
                          <RequiredLabel htmlFor="country" required>
                            Country
                          </RequiredLabel>
                          <Input
                            id="country"
                            name="country"
                            value={signup.country}
                            onChange={handleSignupChange}
                            placeholder="Country"
                            autoComplete="country-name"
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

                    <Button
                      type="submit"
                      size="lg"
                      className="w-full"
                      disabled={loading}
                    >
                      <UserPlus className="h-4 w-4" aria-hidden="true" />
                      <span>
                        {loading ? "Creating account..." : "Create Account"}
                      </span>
                    </Button>
                  </form>
                </TabsContent>
              )}
            </Tabs>
          </SectionPanel>
        </div>
      </div>
    </PageContainer>
  );
}
