// import { useEffect, useMemo, useState } from "react";
// import { toast } from "sonner";
// import { authService } from "@/services/authService";

// const initialSignup = {
//   firstName: "",
//   middleName: "",
//   lastName: "",
//   email: "",
//   mobile: "",
//   password: "",
//   confirmPassword: "",
//   line1: "",
//   line2: "",
//   city: "",
//   state: "",
//   pincode: "",
//   country: "INDIA",
// };

// const initialLogin = {
//   credential: "",
//   password: "",
//   rememberMe: false,
// };

// const OTP_DRAFT_KEY = "complaint_portal_signup_draft";
// const OTP_STEP_KEY = "complaint_portal_signup_step";

// export function useAuthFlow(navigate) {
//   const [signup, setSignup] = useState(initialSignup);
//   const [login, setLogin] = useState(initialLogin);
//   const [signupPasswordVisible, setSignupPasswordVisible] = useState(false);
//   const [signupConfirmVisible, setSignupConfirmVisible] = useState(false);
//   const [loginPasswordVisible, setLoginPasswordVisible] = useState(false);
//   const [loading, setLoading] = useState(false);
//   const [message, setMessage] = useState("");
//   const [signupStep, setSignupStep] = useState(1);
//   const [otpInfo, setOtpInfo] = useState({
//     emailOtp: "",
//     mobileOtp: "",
//     signupSessionId: "",
//     expiresAt: null,
//     emailMasked: "",
//     mobileMasked: "",
//   });

//   const hasDraft = useMemo(() => {
//     return Object.values(signup).some((v) => String(v || "").trim() !== "");
//   }, [signup]);

//   useEffect(() => {
//     try {
//       const savedDraft = localStorage.getItem(OTP_DRAFT_KEY);
//       const savedStep = localStorage.getItem(OTP_STEP_KEY);
//       if (savedDraft) setSignup(JSON.parse(savedDraft));
//       if (savedStep) setSignupStep(Number(savedStep) || 1);
//     } catch {
//       // ignore broken localStorage data
//     }
//   }, []);

//   useEffect(() => {
//     if (signupStep === 1 && hasDraft) {
//       localStorage.setItem(OTP_DRAFT_KEY, JSON.stringify(signup));
//       localStorage.setItem(OTP_STEP_KEY, String(signupStep));
//     }
//   }, [signup, signupStep, hasDraft]);

//   const clearSignupDraft = () => {
//     localStorage.removeItem(OTP_DRAFT_KEY);
//     localStorage.removeItem(OTP_STEP_KEY);
//   };

//   const handleSignupChange = (e) => {
//     const { name, value } = e.target;
//     setSignup((prev) => ({ ...prev, [name]: value }));
//   };

//   const handleLoginChange = (e) => {
//     const { name, type, checked, value } = e.target;
//     setLogin((prev) => ({
//       ...prev,
//       [name]: type === "checkbox" ? checked : value,
//     }));
//   };

//   const submitSignupStart = async (e) => {
//     e.preventDefault();
//     setMessage("");

//     if (signup.password !== signup.confirmPassword) {
//       setMessage("Passwords do not match.");
//       return;
//     }

//     if (!signup.firstName || !signup.lastName || !signup.email || !signup.mobile) {
//       setMessage("Please fill all required fields.");
//       return;
//     }

//     setLoading(true);
//     try {
//       const payload = {
//         firstName: signup.firstName,
//         middleName: signup.middleName,
//         lastName: signup.lastName,
//         email: signup.email,
//         mobile: signup.mobile,
//         password: signup.password,
//         addresses: [
//           {
//             line1: signup.line1,
//             line2: signup.line2,
//             city: signup.city,
//             state: signup.state,
//             pincode: signup.pincode,
//             country: signup.country,
//           },
//         ],
//       };

//       const data = await authService.signupStart(payload);

//       setOtpInfo({
//         emailOtp: "",
//         mobileOtp: "",
//         signupSessionId: data.signupSessionId || "",
//         expiresAt: data.expiresAt || null,
//         emailMasked: data.emailMasked || signup.email,
//         mobileMasked: data.mobileMasked || signup.mobile,
//       });

//       setSignupStep(2);
//       localStorage.setItem(OTP_STEP_KEY, "2");
//       toast.success("OTP sent to email and mobile");
//     } catch (error) {
//       console.error(error);
//       setMessage(error.message || "Signup failed. Please try again.");
//     } finally {
//       setLoading(false);
//     }
//   };

//   const submitVerifyOtp = async (e) => {
//     e.preventDefault();
//     setMessage("");

//     if (!otpInfo.signupSessionId) {
//       setMessage("Signup session missing. Please start again.");
//       return;
//     }

//     if (!otpInfo.emailOtp || !otpInfo.mobileOtp) {
//       setMessage("Enter both OTPs.");
//       return;
//     }

//     setLoading(true);
//     try {
//       const data = await authService.verifyOtp({
//         signupSessionId: otpInfo.signupSessionId,
//         emailOtp: otpInfo.emailOtp,
//         mobileOtp: otpInfo.mobileOtp,
//       });

//       setSignupStep(3);
//       clearSignupDraft();
//       toast.success(data.message || "Account verified successfully");
//     } catch (error) {
//       console.error(error);
//       setMessage(error.message || "OTP verification failed.");
//     } finally {
//       setLoading(false);
//     }
//   };

//   const resendOtp = async () => {
//     setMessage("");

//     if (!otpInfo.signupSessionId) {
//       setMessage("Signup session missing.");
//       return;
//     }

//     try {
//       setLoading(true);
//       const data = await authService.resendOtp({
//         signupSessionId: otpInfo.signupSessionId,
//       });

//       setOtpInfo((prev) => ({
//         ...prev,
//         expiresAt: data.expiresAt || prev.expiresAt,
//       }));

//       toast.success("OTP resent successfully");
//     } catch (error) {
//       console.error(error);
//       setMessage(error.message || "Could not resend OTP.");
//     } finally {
//       setLoading(false);
//     }
//   };

//   const submitLogin = async (e) => {
//     e.preventDefault();
//     setMessage("");
//     setLoading(true);

//     try {
//       const payload = {
//         identifier: login.credential,
//         password: login.password,
//       };

//       const data = await authService.login(payload);

//       toast.success("Login successful");
//       setLogin(initialLogin);

//       if (data?.accessToken) {
//         localStorage.setItem("accessToken", data.accessToken);
//       }
//       if (data?.refreshToken) {
//         localStorage.setItem("refreshToken", data.refreshToken);
//       }

//       // navigate("/dashboard");
//       navigate("/");
//     } catch (error) {
//       console.error(error);
//       setMessage(error.message || "Login failed. Please try again.");
//     } finally {
//       setLoading(false);
//     }
//   };

//   const resetSignupSuccess = () => {
//     setSignupStep(1);
//     setSignup(initialSignup);
//     setOtpInfo({
//       emailOtp: "",
//       mobileOtp: "",
//       signupSessionId: "",
//       expiresAt: null,
//       emailMasked: "",
//       mobileMasked: "",
//     });
//   };

//   return {
//     signup,
//     setSignup,
//     login,
//     setLogin,
//     signupPasswordVisible,
//     setSignupPasswordVisible,
//     signupConfirmVisible,
//     setSignupConfirmVisible,
//     loginPasswordVisible,
//     setLoginPasswordVisible,
//     loading,
//     message,
//     setMessage,
//     signupStep, 
//     setSignupStep,
//     otpInfo,
//     setOtpInfo,
//     handleSignupChange,
//     handleLoginChange,
//     submitSignupStart,
//     submitVerifyOtp,
//     resendOtp,
//     submitLogin,
//     resetSignupSuccess,
//   };
// }