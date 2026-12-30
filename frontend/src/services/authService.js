import { extractError } from "@/utils/extractError";
import { api } from "@/services/api";

const endpoints = {
  signupStart: "/auth/signup/start",
  verifyOtp: "/auth/signup/verify-otp",
  resendOtp: "/auth/signup/resend-otp",
  login: "/auth/login",
  me: "/auth/me",
};

export const signupRequest = async (body) => {
  try {
    const res = await api.post(endpoints.signupStart, body);
    return { token: res.data.token, user: res.data.user };
  } catch (err) {
    throw extractError(err, "Signup failed. Please try again.");
  }
}

export const loginRequest = async (body) => {
  try {
    const res = await api.post(endpoints.login, body);
    return { token: res.data.token, user: res.data.user };
  } catch (err) {
    throw extractError(err, "login failed");
  }
}

export const requestMe = async () => {
  try {
    const res = await api.get(endpoints.me);
    return { token: res.data.token, user: res.data.user };
  } catch (err) {
    throw extractError(err, "login failed");
  }
}