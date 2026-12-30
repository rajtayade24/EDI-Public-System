import { api } from "@/services/api";
import { extractError } from "@/utils/extractError";

export const getNotifications = async () => {
  try {
    const res = await api.get(`/notifications/my`);
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching notifications")
  }
};

export const getUnreadNotifications = async () => {
  const res = await api.get("/notifications/unread");
  return res.data;
};

export const getUnreadNotificationCount = async () => {
  try {
    const res = await api.get(`/notifications/unread-count`);
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching unread notifications count")
  }
};

export const markNotificationAsRead = async (id) => {
  try {
    const res = await api.put(`/notifications/${id}/read`);
    return res.data;
  } catch (err) {
    throw extractError(err, "mark notifications as read")
  }
};