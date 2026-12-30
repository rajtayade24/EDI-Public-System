import { useEffect } from "react";
import SockJS from "sockjs-client/dist/sockjs";
import { Client } from "@stomp/stompjs";
import { toast } from "sonner";
import useAuthStore from "@/store/useAuthStore";

export default function NotificationSocketProvider({ children }) {
  const user = useAuthStore((state) => state.user);

  useEffect(() => {
    if (!user?.id) return;

    const socket = new SockJS("http://localhost:8080/ws");

    const stompClient = new Client({
      webSocketFactory: () => socket,
      reconnectDelay: 5000,
      onConnect: () => {
        stompClient.subscribe(`/topic/users/${user.id}`, (message) => {
          try {
            const notification = JSON.parse(message.body);
            toast.success(notification.title || "New Notification");
            window.dispatchEvent(new CustomEvent("portal:notification-received"));
          } catch (error) {
            console.error("Failed to parse notification payload:", error);
          }
        });
      },
      onDisconnect: () => {
        console.log("WebSocket Disconnected");
      },
      onStompError: (frame) => {
        console.error("STOMP Error:", frame);
      },
    });

    stompClient.activate();

    return () => {
      stompClient.deactivate();
    };
  }, [user]);

  return children;
}
