import { extractError } from "@/utils/extractError";
import { api } from "./api";

export const registerFcmToken = async (token, deviceType = "WEB") => {
  try {
    const res = await api.post("/fcm/register-token", {
      token,
      deviceType,
    });
    return res.data;
  } catch (err) {
    throw extractError(err);
  }
}
export const removeFcmToken = async (token) => {
  try {
    const res = await api.delete("/fcm/remove-token", {
      params: { token },
    });
    return res.data;
  } catch (err) {
    throw extractError(err);
  }
}