
import React, { useEffect, useMemo, useState } from "react";
import { motion } from "framer-motion";
import { Link, useNavigate } from "react-router-dom";
import {
  BadgeCheck,
  ShieldCheck,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Badge } from "@/components/ui/badge";
import { toast } from "sonner";
import { api } from "@/services/api";

import LoginForm from "@/components/auth/LoginForm";
import SignupStepOne from "@/components/auth/SignupStepOne";
import SignupOtpStep from "@/components/auth/SignupOtpStep";
import SignupSuccess from "@/components/auth/SignupSuccess";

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

const OTP_DRAFT_KEY = "complaint_portal_signup_draft";
const OTP_STEP_KEY = "complaint_portal_signup_step";

export default function AuthPage() {
  const navigate = useNavigate();

  const [signup, setSignup] = useState(initialSignup);
  const [login, setLogin] = useState(initialLogin);
  const [signupPasswordVisible, setSignupPasswordVisible] = useState(false);
  const [signupConfirmVisible, setSignupConfirmVisible] = useState(false);
  const [loginPasswordVisible, setLoginPasswordVisible] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [signupStep, setSignupStep] = useState(1);
  const [otpInfo, setOtpInfo] = useState({
    emailOtp: "",
    mobileOtp: "",
    signupSessionId: "",
    expiresAt: null,
    emailMasked: "",
    mobileMasked: "",
  });

  const hasDraft = useMemo(() => {
    return Object.values(signup).some((v) => String(v || "").trim() !== "");
  }, [signup]);

  useEffect(() => {
    try {
      const savedDraft = localStorage.getItem(OTP_DRAFT_KEY);
      const savedStep = localStorage.getItem(OTP_STEP_KEY);
      if (savedDraft) setSignup(JSON.parse(savedDraft));
      if (savedStep) setSignupStep(Number(savedStep) || 1);
    } catch {
      // ignore broken localStorage data
    }
  }, []);

  useEffect(() => {
    if (signupStep === 1 && hasDraft) {
      localStorage.setItem(OTP_DRAFT_KEY, JSON.stringify(signup));
      localStorage.setItem(OTP_STEP_KEY, String(signupStep));
    }
  }, [signup, signupStep, hasDraft]);

  const clearSignupDraft = () => {
    localStorage.removeItem(OTP_DRAFT_KEY);
    localStorage.removeItem(OTP_STEP_KEY);
  };

  const handleSignupChange = (e) => {
    const { name, value } = e.target;
    setSignup((prev) => ({ ...prev, [name]: value }));
  };

  const handleLoginChange = (e) => {
    const { name, type, checked, value } = e.target;
    setLogin((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const submitSignupStart = async (e) => {
    e.preventDefault();
    setMessage("");

    if (signup.password !== signup.confirmPassword) {
      setMessage("Passwords do not match.");
      return;
    }

    if (!signup.firstName || !signup.lastName || !signup.email || !signup.mobile) {
      setMessage("Please fill all required fields.");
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

      const res = await api.post("/auth/signup/start", payload);
      const data = res.data;

      setOtpInfo({
        emailOtp: "",
        mobileOtp: "",
        signupSessionId: data.signupSessionId || "",
        expiresAt: data.expiresAt || null,
        emailMasked: data.emailMasked || signup.email,
        mobileMasked: data.mobileMasked || signup.mobile,
      });

      setSignupStep(2);
      localStorage.setItem(OTP_STEP_KEY, "2");
      toast.success("OTP sent to email and mobile");
    } catch (error) {
      console.error(error);
      setMessage(error.message || "Signup failed. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const submitVerifyOtp = async (e) => {
    e.preventDefault();
    setMessage("");

    if (!otpInfo.signupSessionId) {
      setMessage("Signup session missing. Please start again.");
      return;
    }

    if (!otpInfo.emailOtp || !otpInfo.mobileOtp) {
      setMessage("Enter both OTPs.");
      return;
    }

    setLoading(true);
    try {
      const res = await api.post("/api/auth/signup/verify-otp", {
        signupSessionId: otpInfo.signupSessionId,
        emailOtp: otpInfo.emailOtp,
        mobileOtp: otpInfo.mobileOtp,
      });
      const data = res.data;

      setSignupStep(3);
      clearSignupDraft();
      toast.success(data.message || "Account verified successfully");
    } catch (error) {
      console.error(error);
      setMessage(error.message || "OTP verification failed.");
    } finally {
      setLoading(false);
    }
  };

  const resendOtp = async () => {
    setMessage("");
    if (!otpInfo.signupSessionId) {
      setMessage("Signup session missing.");
      return;
    }

    try {
      setLoading(true);
      const res = await api.post("/api/auth/signup/resend-otp", {
        signupSessionId: otpInfo.signupSessionId,
      });
      const data = res.data;
      setOtpInfo((prev) => ({
        ...prev,
        expiresAt: data.expiresAt || prev.expiresAt,
      }));
      toast.success("OTP resent successfully");
    } catch (error) {
      console.error(error);
      setMessage(error.message || "Could not resend OTP.");
    } finally {
      setLoading(false);
    }
  };

  const renderSignupContent = () => {
    if (signupStep === 1) {
      return (
        <SignupStepOne
          signup={signup}
          handleSignupChange={handleSignupChange}
          signupPasswordVisible={signupPasswordVisible}
          setSignupPasswordVisible={setSignupPasswordVisible}
          signupConfirmVisible={signupConfirmVisible}
          setSignupConfirmVisible={setSignupConfirmVisible}
          submitSignupStart={submitSignupStart}
          loading={loading}
          message={message}
        />
      );
    }

    if (signupStep === 2) {
      return (
        <SignupOtpStep
          otpInfo={otpInfo}
          setOtpInfo={setOtpInfo}
          signup={signup}
          submitVerifyOtp={submitVerifyOtp}
          resendOtp={resendOtp}
          loading={loading}
          message={message}
          setSignupStep={setSignupStep}
        />
      );
    }

    return (
      <SignupSuccess
        setSignupStep={setSignupStep}
        setSignup={setSignup}
        initialSignup={initialSignup}
        setOtpInfo={setOtpInfo}
      />
    );
  };

  return (
    <div className="min-h-screen bg-background text-foreground">
      <div className="container px-4 py-8 sm:px-6 lg:px-8">
        <div className="grid min-h-[calc(100vh-4rem)] items-stretch gap-8 lg:grid-cols-2">
          <div className="hidden min-h-[calc(100vh-4rem)] rounded-3xl bg-gradient-to-br from-primary via-blue-600 to-slate-900 p-10 text-white lg:flex lg:flex-col lg:justify-between">
            <Link to="/">
              <div className="flex items-center gap-3">
                <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-white/15 backdrop-blur-md">
                  <ShieldCheck className="h-6 w-6" />
                </div>
                <div>
                  <h1 className="text-2xl font-bold tracking-tight">Public Service Portal</h1>
                  <p className="text-sm text-white/75">AI-powered complaint and support access</p>
                </div>
              </div>
            </Link>

            <div className="max-w-xl space-y-5">
              <Badge className="rounded-full bg-white/15 px-4 py-2 text-white hover:bg-white/15">
                <BadgeCheck className="mr-2 h-4 w-4" />
                Secure user onboarding
              </Badge>
              <h2 className="text-4xl font-bold leading-tight">
                Sign up or log in to access complaints, tracking, and citizen services.
              </h2>
              <p className="text-base leading-7 text-white/80">
                Create your citizen account with personal details, address, and OTP verification.
                After login, you can file complaints, track status, and check government schemes.
              </p>
            </div>

            <div className="grid gap-4 sm:grid-cols-3">
              <div className="rounded-3xl border border-white/15 bg-white/10 p-4 backdrop-blur-md">
                <p className="text-sm text-white/70">Fast access</p>
                <p className="mt-1 font-semibold">Login in seconds</p>
              </div>
              <div className="rounded-3xl border border-white/15 bg-white/10 p-4 backdrop-blur-md">
                <p className="text-sm text-white/70">Verified users</p>
                <p className="mt-1 font-semibold">Email & mobile</p>
              </div>
              <div className="rounded-3xl border border-white/15 bg-white/10 p-4 backdrop-blur-md">
                <p className="text-sm text-white/70">Secure portal</p>
                <p className="mt-1 font-semibold">Role-based access</p>
              </div>
            </div>
          </div>

          <div className="flex min-h-[calc(100vh-4rem)] items-center justify-center py-6">
            <motion.div
              initial={{ opacity: 0, y: 18 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.45 }}
              className="w-full max-w-3xl"
            >
              <Card className="rounded-3xl border-border bg-card shadow-xl">
                <CardHeader className="space-y-3 border-b border-border/60 p-6 sm:p-8">
                  <CardTitle className="text-2xl text-foreground sm:text-3xl">
                    Citizen Account Access
                  </CardTitle>
                  <p className="text-sm text-muted-foreground">
                    Sign in to your existing account or create a new one in a few steps.
                  </p>
                </CardHeader>

                <CardContent className="p-6 sm:p-8">
                  <Tabs defaultValue="login" className="w-full">
                    <TabsList className="grid h-12 w-full grid-cols-2 rounded-2xl bg-muted p-1">
                      <TabsTrigger value="login" className="rounded-xl text-sm">
                        Login
                      </TabsTrigger>
                      <TabsTrigger value="signup" className="rounded-xl text-sm">
                        Register
                      </TabsTrigger>
                    </TabsList>

                    <TabsContent value="login" className="mt-6">
                      <LoginForm
                        login={login}
                        handleLoginChange={handleLoginChange}
                        loginPasswordVisible={loginPasswordVisible}
                        setLoginPasswordVisible={setLoginPasswordVisible}
                        submitLogin={async (e) => {
                          e.preventDefault();
                          setMessage("");
                          setLoading(true);

                          try {
                            const payload = {
                              identifier: login.credential,
                              password: login.password,
                            };

                            const res = await api.post("/auth/login", payload);

                            toast.success("Login successful");
                            setLogin(initialLogin);
                            navigate("/dashboard");
                          } catch (error) {
                            console.error(error);
                            setMessage(error.message || "Login failed. Please try again.");
                          } finally {
                            setLoading(false);
                          }
                        }}
                        loading={loading}
                        message={message}
                      />
                    </TabsContent>

                    <TabsContent value="signup" className="mt-6">
                      {renderSignupContent()}
                    </TabsContent>
                  </Tabs>
                </CardContent>
              </Card>
            </motion.div>
          </div>
        </div>
      </div>
    </div>
  );
}



// import React from "react";
// import { motion } from "framer-motion";
// import { Link, useNavigate } from "react-router-dom";
// import { BadgeCheck, ShieldCheck } from "lucide-react";
// import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
// import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
// import { Badge } from "@/components/ui/badge";

// import LoginForm from "@/components/auth/LoginForm";
// import SignupStepOne from "@/components/auth/SignupStepOne";
// import SignupOtpStep from "@/components/auth/SignupOtpStep";
// import SignupSuccess from "@/components/auth/SignupSuccess";
// import { useAuthFlow } from "@/hooks/useAuthFlow";

// export default function AuthPage() {
//   const navigate = useNavigate();

//   const {
//     signup,
//     setSignup,
//     login,
//     handleSignupChange,
//     handleLoginChange,
//     signupPasswordVisible,
//     setSignupPasswordVisible,
//     signupConfirmVisible,
//     setSignupConfirmVisible,
//     loginPasswordVisible,
//     setLoginPasswordVisible,
//     loading,
//     message,
//     signupStep,
//     setSignupStep,
//     otpInfo,
//     setOtpInfo,
//     submitSignupStart,
//     submitVerifyOtp,
//     resendOtp,
//     submitLogin,
//     resetSignupSuccess,
//   } = useAuthFlow(navigate);

//   const renderSignupContent = () => {
//     if (signupStep === 1) {
//       return (
//         <SignupStepOne
//           signup={signup}
//           handleSignupChange={handleSignupChange}
//           signupPasswordVisible={signupPasswordVisible}
//           setSignupPasswordVisible={setSignupPasswordVisible}
//           signupConfirmVisible={signupConfirmVisible}
//           setSignupConfirmVisible={setSignupConfirmVisible}
//           submitSignupStart={submitSignupStart}
//           loading={loading}
//           message={message}
//         />
//       );
//     }

//     if (signupStep === 2) {
//       return (
//         <SignupOtpStep
//           otpInfo={otpInfo}
//           setOtpInfo={setOtpInfo}
//           signup={signup}
//           submitVerifyOtp={submitVerifyOtp}
//           resendOtp={resendOtp}
//           loading={loading}
//           message={message}
//           setSignupStep={setSignupStep}
//         />
//       );
//     }

//     return (
//       <SignupSuccess
//         setSignupStep={setSignupStep}
//         setSignup={setSignup}
//         initialSignup={{
//           firstName: "",
//           middleName: "",
//           lastName: "",
//           email: "",
//           mobile: "",
//           password: "",
//           confirmPassword: "",
//           line1: "",
//           line2: "",
//           city: "",
//           state: "",
//           pincode: "",
//           country: "INDIA",
//         }}
//         setOtpInfo={setOtpInfo}
//       />
//     );
//   };

//   return (
//     <div className="min-h-screen bg-background text-foreground">
//       <div className="container px-4 py-8 sm:px-6 lg:px-8">
//         <div className="grid min-h-[calc(100vh-4rem)] items-stretch gap-8 lg:grid-cols-2">
//           <div className="hidden min-h-[calc(100vh-4rem)] rounded-3xl bg-gradient-to-br from-primary via-blue-600 to-slate-900 p-10 text-white lg:flex lg:flex-col lg:justify-between">
//             <Link to="/">
//               <div className="flex items-center gap-3">
//                 <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-white/15 backdrop-blur-md">
//                   <ShieldCheck className="h-6 w-6" />
//                 </div>
//                 <div>
//                   <h1 className="text-2xl font-bold tracking-tight">
//                     Public Service Portal
//                   </h1>
//                   <p className="text-sm text-white/75">
//                     AI-powered complaint and support access
//                   </p>
//                 </div>
//               </div>
//             </Link>

//             <div className="max-w-xl space-y-5">
//               <Badge className="rounded-full bg-white/15 px-4 py-2 text-white hover:bg-white/15">
//                 <BadgeCheck className="mr-2 h-4 w-4" />
//                 Secure user onboarding
//               </Badge>
//               <h2 className="text-4xl font-bold leading-tight">
//                 Sign up or log in to access complaints, tracking, and citizen services.
//               </h2>
//               <p className="text-base leading-7 text-white/80">
//                 Create your citizen account with personal details, address, and OTP verification.
//                 After login, you can file complaints, track status, and check government schemes.
//               </p>
//             </div>

//             <div className="grid gap-4 sm:grid-cols-3">
//               <div className="rounded-3xl border border-white/15 bg-white/10 p-4 backdrop-blur-md">
//                 <p className="text-sm text-white/70">Fast access</p>
//                 <p className="mt-1 font-semibold">Login in seconds</p>
//               </div>
//               <div className="rounded-3xl border border-white/15 bg-white/10 p-4 backdrop-blur-md">
//                 <p className="text-sm text-white/70">Verified users</p>
//                 <p className="mt-1 font-semibold">Email & mobile</p>
//               </div>
//               <div className="rounded-3xl border border-white/15 bg-white/10 p-4 backdrop-blur-md">
//                 <p className="text-sm text-white/70">Secure portal</p>
//                 <p className="mt-1 font-semibold">Role-based access</p>
//               </div>
//             </div>
//           </div>

//           <div className="flex min-h-[calc(100vh-4rem)] items-center justify-center py-6">
//             <motion.div
//               initial={{ opacity: 0, y: 18 }}
//               animate={{ opacity: 1, y: 0 }}
//               transition={{ duration: 0.45 }}
//               className="w-full max-w-3xl"
//             >
//               <Card className="rounded-3xl border-border bg-card shadow-xl">
//                 <CardHeader className="space-y-3 border-b border-border/60 p-6 sm:p-8">
//                   <CardTitle className="text-2xl text-foreground sm:text-3xl">
//                     Citizen Account Access
//                   </CardTitle>
//                   <p className="text-sm text-muted-foreground">
//                     Sign in to your existing account or create a new one in a few steps.
//                   </p>
//                 </CardHeader>

//                 <CardContent className="p-6 sm:p-8">
//                   <Tabs defaultValue="login" className="w-full">
//                     <TabsList className="grid h-12 w-full grid-cols-2 rounded-2xl bg-muted p-1">
//                       <TabsTrigger value="login" className="rounded-xl text-sm">
//                         Login
//                       </TabsTrigger>
//                       <TabsTrigger value="signup" className="rounded-xl text-sm">
//                         Register
//                       </TabsTrigger>
//                     </TabsList>

//                     <TabsContent value="login" className="mt-6">
//                       <LoginForm
//                         login={login}
//                         handleLoginChange={handleLoginChange}
//                         loginPasswordVisible={loginPasswordVisible}
//                         setLoginPasswordVisible={setLoginPasswordVisible}
//                         submitLogin={submitLogin}
//                         loading={loading}
//                         message={message}
//                       />
//                     </TabsContent>

//                     <TabsContent value="signup" className="mt-6">
//                       {renderSignupContent()}
//                     </TabsContent>
//                   </Tabs>
//                 </CardContent>
//               </Card>
//             </motion.div>
//           </div>
//         </div>
//       </div>
//     </div>
//   );
// }
