import React, { useMemo, useState } from "react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { Menu, Shield } from "lucide-react";
import FcmInitializer from "@/components/FcmInitializer";
import Footer from "@/components/Footer";
import NotificationSocketProvider from "@/components/NotificationSocketProvider";
import PortalHeader from "@/components/PortalHeader";
import { PageBreadcrumb } from "@/components/common";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import { cn } from "@/lib/utils";

function SidebarContent({
  roleLabel,
  badgeVariant = "neutral",
  portalTitle,
  portalSubtitle,
  navItems,
  noticeTitle,
  noticeText,
  noticeIcon,
  onNavigate,
}) {
  const NoticeIcon = noticeIcon;

  const linkClass = ({ isActive }) =>
    cn(
      "flex w-full items-center gap-2.5 rounded-md border-l-2 px-3 py-2.5 text-left text-sm font-medium transition-colors",
      isActive
        ? "border-primary bg-primary text-primary-foreground"
        : "border-transparent text-foreground hover:bg-muted"
    );

  return (
    <div className="flex flex-col gap-4">
      <div className="rounded-md border border-border bg-surface-subtle p-3.5">
        <div className="flex items-center justify-between gap-2">
          <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            Active Role
          </span>
          <Badge variant={badgeVariant}>{roleLabel}</Badge>
        </div>
        <h2 className="mt-2 text-base font-semibold text-foreground">
          {portalTitle}
        </h2>
        <p className="mt-1 text-xs leading-5 text-muted-foreground">
          {portalSubtitle}
        </p>
      </div>

      <nav aria-label={`${portalTitle} navigation`} className="space-y-1">
        <p className="px-2 pb-1 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
          Workspace Navigation
        </p>
        {navItems.map((item) => {
          const IconComponent = item.icon;
          return (
            <NavLink
              key={item.path}
              to={item.path}
              end={item.end}
              onClick={onNavigate}
              className={linkClass}
            >
              {IconComponent ? (
                <IconComponent className="h-4 w-4 shrink-0" aria-hidden="true" />
              ) : null}
              <span>{item.label}</span>
            </NavLink>
          );
        })}
      </nav>

      {noticeText ? (
        <div className="rounded-md border border-border bg-surface-subtle/60 p-3.5 text-xs leading-5 text-muted-foreground">
          <div className="flex items-center gap-1.5 font-semibold text-foreground">
            {NoticeIcon ? (
              <NoticeIcon
                className="h-3.5 w-3.5 shrink-0 text-secondary-blue"
                aria-hidden="true"
              />
            ) : null}
            <span>{noticeTitle || "Portal Notice"}</span>
          </div>
          <p className="mt-1.5">{noticeText}</p>
        </div>
      ) : null}
    </div>
  );
}

export default function RolePortalShell({
  roleLabel,
  badgeVariant = "neutral",
  portalTitle,
  portalSubtitle,
  dashboardPath,
  navItems = [],
  resolveBreadcrumbs,
  noticeTitle,
  noticeText,
  noticeIcon,
}) {
  const [mobileDrawerOpen, setMobileDrawerOpen] = useState(false);
  const location = useLocation();

  const breadcrumbItems = useMemo(() => {
    if (typeof resolveBreadcrumbs === "function") {
      const custom = resolveBreadcrumbs(location.pathname);
      if (Array.isArray(custom) && custom.length > 0) {
        return custom;
      }
    }

    const activeNav = navItems.find(
      (item) =>
        location.pathname === item.path ||
        (item.path !== "/" && location.pathname.startsWith(`${item.path}/`))
    );

    const items = [{ label: portalTitle, to: dashboardPath }];
    if (activeNav && activeNav.path !== dashboardPath) {
      items.push({ label: activeNav.label });
    } else if (activeNav) {
      items[0] = { label: activeNav.label };
    } else {
      items.push({ label: "Overview" });
    }
    return items;
  }, [dashboardPath, location.pathname, navItems, portalTitle, resolveBreadcrumbs]);

  const currentPageLabel =
    breadcrumbItems[breadcrumbItems.length - 1]?.label || portalTitle;

  return (
    <NotificationSocketProvider>
      <FcmInitializer />
      <div className="flex min-h-screen flex-col bg-background text-foreground">
        <PortalHeader />

        <div className="mx-auto w-full max-w-7xl flex-1 px-4 py-5 sm:px-6 lg:px-8 lg:py-6">
          {/* Mobile / Tablet Role Drawer Bar */}
          <div className="mb-4 flex items-center justify-between gap-3 rounded-lg border border-border bg-card px-3.5 py-2.5 shadow-xs lg:hidden">
            <div className="flex min-w-0 items-center gap-2">
              <Shield
                className="h-4 w-4 shrink-0 text-primary"
                aria-hidden="true"
              />
              <div className="min-w-0">
                <p className="truncate text-xs font-semibold uppercase tracking-wide text-secondary-blue">
                  {roleLabel}
                </p>
                <p className="truncate text-sm font-medium text-foreground">
                  {currentPageLabel}
                </p>
              </div>
            </div>

            <Sheet open={mobileDrawerOpen} onOpenChange={setMobileDrawerOpen}>
              <SheetTrigger asChild>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  aria-label={`Open ${portalTitle} menu`}
                >
                  <Menu className="h-4 w-4" aria-hidden="true" />
                  <span>Menu</span>
                </Button>
              </SheetTrigger>

              <SheetContent
                side="left"
                className="w-[min(290px,calc(100vw-1rem))] overflow-y-auto p-4 sm:w-[320px]"
              >
                <SheetHeader className="mb-4 border-b border-border pb-3 text-left">
                  <SheetTitle className="text-base font-semibold">
                    {portalTitle}
                  </SheetTitle>
                  <SheetDescription className="text-xs">
                    {roleLabel} workspace navigation
                  </SheetDescription>
                </SheetHeader>

                <SidebarContent
                  roleLabel={roleLabel}
                  badgeVariant={badgeVariant}
                  portalTitle={portalTitle}
                  portalSubtitle={portalSubtitle}
                  navItems={navItems}
                  noticeTitle={noticeTitle}
                  noticeText={noticeText}
                  noticeIcon={noticeIcon}
                  onNavigate={() => setMobileDrawerOpen(false)}
                />
              </SheetContent>
            </Sheet>
          </div>

          {/* Desktop Two-Column Portal Grid */}
          <div className="grid gap-6 lg:grid-cols-[260px_minmax(0,1fr)]">
            <aside className="hidden h-fit rounded-lg border border-border bg-card p-4 shadow-xs lg:sticky lg:top-28 lg:block">
              <SidebarContent
                roleLabel={roleLabel}
                badgeVariant={badgeVariant}
                portalTitle={portalTitle}
                portalSubtitle={portalSubtitle}
                navItems={navItems}
                noticeTitle={noticeTitle}
                noticeText={noticeText}
                noticeIcon={noticeIcon}
              />
            </aside>

            <main
              id="main-content"
              tabIndex={-1}
              className="min-w-0 space-y-4 focus:outline-none"
            >
              <PageBreadcrumb items={breadcrumbItems} className="mb-0" />

              <div className="min-w-0 rounded-lg border border-border bg-card p-4 shadow-xs sm:p-6">
                <Outlet />
              </div>
            </main>
          </div>
        </div>

        <Footer />
      </div>
    </NotificationSocketProvider>
  );
}
