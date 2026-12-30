import React, { useCallback, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { AlertCircle, RefreshCw } from "lucide-react";
import {
  DropdownMenuContent,
  DropdownMenuLabel,
  DropdownMenuSeparator,
} from "@/components/ui/dropdown-menu";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import {
  getNotifications,
  markNotificationAsRead,
} from "@/services/notificationService";
import useAuthStore from "@/store/useAuthStore";
import { formatDate } from "@/utils/formatDate";
import { toast } from "sonner";

const NotificationsDropdown = ({ onCountChange }) => {
  const user = useAuthStore((s) => s.user);
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const navigate = useNavigate();

  const syncUnreadCount = useCallback(
    (list) => {
      if (typeof onCountChange === "function") {
        const unread = list.filter((item) => !item.read).length;
        onCountChange(unread);
      }
    },
    [onCountChange]
  );

  const loadNotifications = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const ns = await getNotifications();
      const list = Array.isArray(ns) ? ns : [];
      setNotifications(list);
      syncUnreadCount(list);
    } catch (err) {
      console.error("Failed to fetch notifications:", err);
      setError("Unable to load notifications.");
      setNotifications([]);
    } finally {
      setLoading(false);
    }
  }, [syncUnreadCount]);

  useEffect(() => {
    let active = true;

    async function initLoad() {
      setLoading(true);
      setError("");
      try {
        const ns = await getNotifications();
        if (!active) return;
        const list = Array.isArray(ns) ? ns : [];
        setNotifications(list);
        syncUnreadCount(list);
      } catch (err) {
        console.error("Failed to fetch notifications:", err);
        if (!active) return;
        setError("Unable to load notifications.");
        setNotifications([]);
      } finally {
        if (active) setLoading(false);
      }
    }

    initLoad();

    const handleSocketEvent = () => {
      initLoad();
    };
    window.addEventListener("portal:notification-received", handleSocketEvent);

    return () => {
      active = false;
      window.removeEventListener(
        "portal:notification-received",
        handleSocketEvent
      );
    };
  }, [syncUnreadCount]);

  const handleClick = async (notification) => {
    try {
      if (!notification.read) {
        await markNotificationAsRead(notification.id);
        setNotifications((prev) => {
          const updated = prev.map((item) =>
            item.id === notification.id ? { ...item, read: true } : item
          );
          syncUnreadCount(updated);
          return updated;
        });
      }

      const id = notification?.complaint?.complaintId;

      if (!id) {
        toast.error("Complaint no longer exists.");
        return;
      }

      const actionPath = `complaints/${id}`;
      if (user?.role === "CITIZEN") navigate(`/citizen/${actionPath}`);
      else if (user?.role === "OFFICER") navigate(`/officer/${actionPath}`);
      else if (user?.role === "DEPARTMENT_ADMIN") navigate(`/admin/${actionPath}`);
      else if (user?.role === "SUPER_ADMIN") navigate(`/super-admin/${actionPath}`);
    } catch (err) {
      console.error("Failed to mark notification as read:", err);
      toast.error("Unable to open notification.");
    }
  };

  return (
    <DropdownMenuContent
      align="end"
      className="w-[min(20rem,calc(100vw-1rem))] rounded-md border-border bg-popover p-2 text-popover-foreground shadow-md"
    >
      <div className="flex items-center justify-between px-2 py-1.5">
        <DropdownMenuLabel className="p-0 text-sm font-semibold text-foreground">
          Notifications
        </DropdownMenuLabel>
        <Button
          type="button"
          variant="ghost"
          size="sm"
          onClick={loadNotifications}
          disabled={loading}
          className="h-7 px-2 text-xs"
          aria-label="Refresh notifications"
        >
          <RefreshCw
            className={`h-3.5 w-3.5 ${loading ? "animate-spin" : ""}`}
            aria-hidden="true"
          />
          <span>Refresh</span>
        </Button>
      </div>
      <DropdownMenuSeparator />

      <div className="max-h-[min(20rem,60vh)] space-y-1.5 overflow-y-auto p-1">
        {loading ? (
          <div className="space-y-2 p-1">
            <Skeleton className="h-14 w-full" />
            <Skeleton className="h-14 w-full" />
          </div>
        ) : error ? (
          <div className="rounded-md border border-destructive/30 bg-destructive/5 p-3 text-xs text-destructive">
            <div className="flex items-center gap-2 font-medium">
              <AlertCircle className="h-4 w-4 shrink-0" aria-hidden="true" />
              <span>{error}</span>
            </div>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={loadNotifications}
              className="mt-2 h-7 text-xs"
            >
              Try again
            </Button>
          </div>
        ) : notifications.length === 0 ? (
          <div className="px-3 py-5 text-center text-sm text-muted-foreground">
            No notifications available.
          </div>
        ) : (
          notifications.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => handleClick(item)}
              className={`w-full rounded-md border px-3 py-2.5 text-left transition-colors hover:bg-muted ${
                item.read
                  ? "border-transparent bg-background opacity-85"
                  : "border-info/30 bg-info/5"
              }`}
            >
              <div className="flex items-start justify-between gap-2">
                <p className="text-sm font-semibold text-foreground">
                  {item.title}
                </p>

                {!item.read && (
                  <span className="shrink-0 rounded-sm border border-info/30 bg-info/15 px-1.5 py-0.5 text-[10px] font-semibold uppercase tracking-wide text-info">
                    New
                  </span>
                )}
              </div>

              <p className="mt-1 text-xs leading-5 text-muted-foreground">
                {item.message}
              </p>

              {item.createdAt ? (
                <p className="mt-1.5 text-[11px] text-muted-foreground">
                  {formatDate(item.createdAt)}
                </p>
              ) : null}
            </button>
          ))
        )}
      </div>
    </DropdownMenuContent>
  );
};

export default NotificationsDropdown;
