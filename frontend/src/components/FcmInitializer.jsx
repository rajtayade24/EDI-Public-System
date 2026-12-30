import { useEffect } from "react";
import { registerFcmToken } from "@/services/fcmService";
import useAuthStore from "@/store/useAuthStore";
import { listenForegroundMessages, requestNotificationPermission } from "@/services/firebase";
import { toast } from "sonner";

export default function FcmInitializer() {
  const user = useAuthStore((state) => state.user);

  useEffect(() => {
    const init = async () => {
      if (!user?.id) return;

      try {
        const token = await requestNotificationPermission();

        if (token) {
          await registerFcmToken(token, "WEB");
          console.log("FCM token registered:", token);
        }

        listenForegroundMessages((payload) => {
          const title = payload.notification?.title || "New Notification";
          const body = payload.notification?.body || "";

          toast.success(`${title}: ${body}`);
        });
      } catch (error) {
        console.error("FCM init failed:", error);
      }
    };

    init();
  }, [user?.id]);

  return null;
}