import React, { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import {
  Bell,
  ChevronDown,
  FilePlus2,
  FileText,
  Home,
  Info,
  LayoutDashboard,
  LogIn,
  LogOut,
  Menu,
  Moon,
  Sun,
  User,
} from "lucide-react";
import useAuthStore from "@/store/useAuthStore";
import LogoBar from "./LogoBar";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import {
  Sheet,
  SheetContent,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import { getUnreadNotificationCount } from "@/services/notificationService";
import NotificationsDropdown from "./NotificationsDropdown";
import { cn } from "@/lib/utils";

const roleLabelMap = {
  CITIZEN: "Citizen",
  OFFICER: "Officer",
  DEPARTMENT_ADMIN: "Department Admin",
  SUPER_ADMIN: "Super Admin",
};

const roleRouteMap = {
  CITIZEN: {
    dashboard: "/citizen/dashboard",
    profile: "/me",
  },
  OFFICER: {
    dashboard: "/officer/dashboard",
    profile: "/me",
  },
  DEPARTMENT_ADMIN: {
    dashboard: "/admin/dashboard",
    profile: "/me",
  },
  SUPER_ADMIN: {
    dashboard: "/super-admin/dashboard",
    profile: "/me",
  },
};

const roleBadgeVariant = {
  CITIZEN: "success",
  OFFICER: "info",
  DEPARTMENT_ADMIN: "secondary",
  SUPER_ADMIN: "destructive",
};

export default function PortalHeader() {
  const { isAuthenticated, user, logout } = useAuthStore();
  const toggleDarkMode = useAuthStore((s) => s.toggleDarkMode);
  const darkMode = useAuthStore((s) => s.darkMode);
  const navigate = useNavigate();
  const location = useLocation();

  const [mobileOpen, setMobileOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);

  const role = (user?.role || "GUEST").toUpperCase();
  const dashboardPath = roleRouteMap[role]?.dashboard || "/";
  const profilePath = roleRouteMap[role]?.profile || "/login";
  const roleLabel = roleLabelMap[role] || "Guest";
  const canFileComplaint = !isAuthenticated || role === "CITIZEN";

  useEffect(() => {
    let active = true;

    async function fetchCount() {
      if (!isAuthenticated) {
        if (active) setUnreadCount(0);
        return;
      }
      try {
        const count = await getUnreadNotificationCount();
        if (active) setUnreadCount(Number(count) || 0);
      } catch (error) {
        console.error("Failed to fetch unread count:", error);
        if (active) setUnreadCount(0);
      }
    }

    fetchCount();

    const handleSocketEvent = () => {
      fetchCount();
    };
    window.addEventListener("portal:notification-received", handleSocketEvent);

    return () => {
      active = false;
      window.removeEventListener(
        "portal:notification-received",
        handleSocketEvent
      );
    };
  }, [isAuthenticated]);

  const navItems = [
    isAuthenticated
      ? { label: "Dashboard", to: dashboardPath, icon: LayoutDashboard }
      : { label: "Home", to: "/", icon: Home },
    { label: "Services", to: "/services", icon: FileText },
    { label: "About", to: "/about", icon: Info },
    ...(canFileComplaint
      ? [{ label: "Register Complaint", to: "/complaint", icon: FilePlus2 }]
      : []),
  ];

  const isNavActive = (path) => {
    if (path === "/") return location.pathname === "/";
    return (
      location.pathname === path || location.pathname.startsWith(`${path}/`)
    );
  };

  const handleLogout = () => {
    logout();
    setMobileOpen(false);
    navigate("/login");
  };

  return (
    <header className="sticky top-0 z-50 border-b border-border bg-card text-foreground shadow-xs">
      {/* Slim Utility & Accessibility Strip */}
      <div className="border-b border-primary/20 bg-primary text-primary-foreground">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-2 px-4 py-1.5 text-xs sm:px-6 lg:px-8">
          <div className="flex items-center gap-3">
            <a
              href="#main-content"
              className="sr-only focus:not-sr-only focus:inline-flex focus:items-center focus:rounded-sm focus:bg-card focus:px-2.5 focus:py-1 focus:text-xs focus:font-semibold focus:text-foreground"
            >
              Skip to main content
            </a>
            <span className="font-medium tracking-wide">
              Digital Grievance &amp; Public Service Portal
            </span>
          </div>

          <div className="flex items-center gap-3">
            <span className="hidden text-primary-foreground/80 sm:inline">
              Keyboard &amp; Screen-Reader Friendly
            </span>
            <button
              type="button"
              onClick={toggleDarkMode}
              className="inline-flex items-center gap-1.5 rounded-sm border border-primary-foreground/25 bg-primary-foreground/10 px-2 py-0.5 text-xs font-medium text-primary-foreground transition-colors hover:bg-primary-foreground/20"
              aria-label={darkMode ? "Switch to light mode" : "Switch to dark mode"}
            >
              {darkMode ? (
                <>
                  <Sun className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Light</span>
                </>
              ) : (
                <>
                  <Moon className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Dark</span>
                </>
              )}
            </button>
          </div>
        </div>
      </div>

      {/* Subtle institutional trim */}
      <div className="h-0.5 w-full bg-saffron" aria-hidden="true" />

      {/* Main Identity & Navigation Row */}
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
        <Link
          to={isAuthenticated ? dashboardPath : "/"}
          className="min-w-0 flex-1 rounded-sm md:flex-initial"
        >
          <LogoBar role={role} />
        </Link>

        <nav
          aria-label="Primary navigation"
          className="hidden items-center gap-1 md:flex"
        >
          {navItems.map((item) => {
            const IconComponent = item.icon;
            const active = isNavActive(item.to);
            return (
              <Link
                key={item.to}
                to={item.to}
                aria-current={active ? "page" : undefined}
                className={cn(
                  "inline-flex items-center gap-1.5 rounded-md px-3 py-2 text-sm font-medium transition-colors",
                  active
                    ? "bg-accent text-primary font-semibold"
                    : "text-muted-foreground hover:bg-muted hover:text-foreground"
                )}
              >
                <IconComponent className="h-4 w-4 shrink-0" aria-hidden="true" />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="flex shrink-0 items-center gap-2">
          {isAuthenticated && (
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button
                  variant="outline"
                  size="icon"
                  aria-label={
                    unreadCount > 0
                      ? `Notifications (${unreadCount} unread)`
                      : "Notifications"
                  }
                  className="relative"
                >
                  <Bell className="h-4 w-4" aria-hidden="true" />
                  {unreadCount > 0 && (
                    <span className="absolute -right-1 -top-1 flex h-4 min-w-4 items-center justify-center rounded-sm bg-destructive px-1 text-[10px] font-semibold text-destructive-foreground">
                      {unreadCount}
                    </span>
                  )}
                </Button>
              </DropdownMenuTrigger>

              <NotificationsDropdown onCountChange={setUnreadCount} />
            </DropdownMenu>
          )}

          {!isAuthenticated ? (
            <Button asChild size="default" className="hidden sm:inline-flex">
              <Link to="/login">
                <LogIn className="h-4 w-4" aria-hidden="true" />
                <span>Login</span>
              </Link>
            </Button>
          ) : (
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button
                  variant="outline"
                  className="hidden h-10 items-center gap-2.5 px-3 sm:inline-flex"
                >
                  <div className="flex h-7 w-7 items-center justify-center rounded-sm bg-muted text-muted-foreground">
                    <User className="h-4 w-4" aria-hidden="true" />
                  </div>
                  <div className="text-left leading-tight">
                    <p className="text-xs font-semibold text-foreground">
                      {user?.firstName || "Account"}
                    </p>
                    <p className="text-[11px] text-muted-foreground">
                      {roleLabel}
                    </p>
                  </div>
                  <ChevronDown
                    className="h-4 w-4 text-muted-foreground"
                    aria-hidden="true"
                  />
                </Button>
              </DropdownMenuTrigger>

              <DropdownMenuContent align="end" className="w-60 p-1.5">
                <DropdownMenuLabel className="px-2.5 py-2">
                  <div className="flex flex-col gap-0.5">
                    <span className="text-sm font-semibold text-foreground">
                      {user?.firstName || "User"}
                    </span>
                    <span className="truncate text-xs font-normal text-muted-foreground">
                      {user?.email || user?.mobile || roleLabel}
                    </span>
                  </div>
                </DropdownMenuLabel>
                <DropdownMenuSeparator />
                <DropdownMenuItem asChild className="px-2.5 py-2">
                  <Link to={dashboardPath} className="flex items-center gap-2">
                    <LayoutDashboard className="h-4 w-4" aria-hidden="true" />
                    <span>Dashboard</span>
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuItem asChild className="px-2.5 py-2">
                  <Link to={profilePath} className="flex items-center gap-2">
                    <User className="h-4 w-4" aria-hidden="true" />
                    <span>Profile</span>
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem
                  onClick={handleLogout}
                  className="px-2.5 py-2 text-destructive focus:text-destructive"
                >
                  <LogOut className="h-4 w-4" aria-hidden="true" />
                  <span>Logout</span>
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          )}

          {/* Mobile Navigation Drawer */}
          <Sheet open={mobileOpen} onOpenChange={setMobileOpen}>
            <SheetTrigger asChild>
              <Button
                variant="outline"
                size="icon"
                className="md:hidden"
                aria-label="Open navigation menu"
              >
                <Menu className="h-4 w-4" aria-hidden="true" />
              </Button>
            </SheetTrigger>

            <SheetContent
              side="right"
              className="w-[min(300px,calc(100vw-1rem))] overflow-y-auto p-0 sm:w-[320px]"
            >
              <SheetHeader className="border-b border-border px-5 py-4 text-left">
                <SheetTitle>
                  <LogoBar role={role} />
                </SheetTitle>
              </SheetHeader>

              <div className="space-y-5 p-5">
                {isAuthenticated && (
                  <div className="rounded-md border border-border bg-surface-subtle p-3.5">
                    <p className="text-sm font-semibold text-foreground">
                      {user?.firstName || "User"}
                    </p>
                    <p className="mt-0.5 truncate text-xs text-muted-foreground">
                      {user?.email || user?.mobile || "Authenticated account"}
                    </p>
                    <Badge
                      variant={roleBadgeVariant[role] || "neutral"}
                      className="mt-2.5"
                    >
                      {roleLabel}
                    </Badge>
                  </div>
                )}

                <nav aria-label="Mobile navigation" className="space-y-1">
                  {navItems.map((item) => {
                    const IconComponent = item.icon;
                    const active = isNavActive(item.to);
                    return (
                      <Link
                        key={item.to}
                        to={item.to}
                        onClick={() => setMobileOpen(false)}
                        aria-current={active ? "page" : undefined}
                        className={cn(
                          "flex items-center gap-2.5 rounded-md px-3 py-2.5 text-sm font-medium transition-colors",
                          active
                            ? "bg-accent text-primary font-semibold"
                            : "text-foreground hover:bg-muted"
                        )}
                      >
                        <IconComponent className="h-4 w-4 shrink-0" aria-hidden="true" />
                        <span>{item.label}</span>
                      </Link>
                    );
                  })}

                  {isAuthenticated && (
                    <Link
                      to={profilePath}
                      onClick={() => setMobileOpen(false)}
                      className="flex items-center gap-2.5 rounded-md px-3 py-2.5 text-sm font-medium text-foreground transition-colors hover:bg-muted"
                    >
                      <User className="h-4 w-4 shrink-0" aria-hidden="true" />
                      <span>Profile</span>
                    </Link>
                  )}
                </nav>

                <div className="border-t border-border pt-4">
                  {isAuthenticated ? (
                    <Button
                      onClick={handleLogout}
                      variant="outline"
                      className="w-full"
                    >
                      <LogOut className="h-4 w-4" aria-hidden="true" />
                      <span>Logout</span>
                    </Button>
                  ) : (
                    <Button className="w-full" asChild>
                      <Link to="/login" onClick={() => setMobileOpen(false)}>
                        <LogIn className="h-4 w-4" aria-hidden="true" />
                        <span>Login</span>
                      </Link>
                    </Button>
                  )}
                </div>
              </div>
            </SheetContent>
          </Sheet>
        </div>
      </div>
    </header>
  );
}
