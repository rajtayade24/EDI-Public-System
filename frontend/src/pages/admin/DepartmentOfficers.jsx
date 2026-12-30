import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  BadgeAlert,
  BadgeInfo,
  BriefcaseBusiness,
  Building2,
  CalendarDays,
  ChevronLeft,
  ChevronRight,
  Clock3,
  Eye,
  Filter,
  Mail,
  Phone,
  RefreshCw,
  Search,
  ShieldCheck,
  UserCog,
  Users,
  X,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import StatCard from "@/components/StatCard";
import { EmptyState, PageHeading, SectionPanel } from "@/components/common";
import { getMyDepartmentOfficers } from "@/services/officerService";

function formatDate(date) {
  if (!date) return "—";
  try {
    return new Date(date).toLocaleString();
  } catch {
    return "—";
  }
}

function AccountStatusBadge({ status }) {
  const key = String(status || "").toUpperCase();
  const variantMap = {
    ACTIVE: "success",
    PENDING: "warning",
    INACTIVE: "neutral",
    BLOCKED: "destructive",
  };
  return (
    <Badge variant={variantMap[key] || "neutral"}>
      {status || "UNKNOWN"}
    </Badge>
  );
}

const emptyPage = {
  content: [],
  totalPages: 0,
  totalElements: 0,
  number: 0,
  size: 10,
};

export default function DepartmentOfficers() {
  const [officersData, setOfficersData] = useState(emptyPage);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [selectedOfficer, setSelectedOfficer] = useState(null);

  const [search, setSearch] = useState("");
  const [accountStatus, setAccountStatus] = useState("ALL");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sortBy, setSortBy] = useState("createdAt");
  const [sortDir, setSortDir] = useState("desc");

  const filter = useMemo(
    () => ({
      search: search.trim() || undefined,
      accountStatus: accountStatus !== "ALL" ? accountStatus : undefined,
      page,
      size,
      sortBy,
      sortDir,
    }),
    [search, accountStatus, page, size, sortBy, sortDir]
  );

  const fetchOfficers = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const data = await getMyDepartmentOfficers(filter);
      setOfficersData(data || emptyPage);
    } catch (err) {
      setError(
        typeof err === "string"
          ? err
          : err?.message || "Failed to load department officers."
      );
      setOfficersData(emptyPage);
    } finally {
      setLoading(false);
    }
  }, [filter]);

  useEffect(() => {
    const timer = setTimeout(() => {
      fetchOfficers();
    }, 300);

    return () => clearTimeout(timer);
  }, [fetchOfficers]);

  const officers = useMemo(() => officersData?.content ?? [], [officersData]);
  const totalPages = officersData?.totalPages ?? 0;
  const currentPage = officersData?.number ?? 0;
  const totalElements = officersData?.totalElements ?? 0;

  const activeCount = useMemo(
    () =>
      officers.filter(
        (o) => (o.accountStatus || "").toUpperCase() === "ACTIVE"
      ).length,
    [officers]
  );

  const pendingCount = useMemo(
    () =>
      officers.filter(
        (o) => (o.accountStatus || "").toUpperCase() === "PENDING"
      ).length,
    [officers]
  );

  const resetFilters = () => {
    setSearch("");
    setAccountStatus("ALL");
    setPage(0);
    setSize(10);
    setSortBy("createdAt");
    setSortDir("desc");
  };

  const applyFilters = () => {
    setPage(0);
    fetchOfficers();
  };

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Department Roster"
        title="Department Officers"
        description="Inspect officers assigned to your department, their contact metadata, and account statuses."
        actions={
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={fetchOfficers}
            disabled={loading}
          >
            <RefreshCw
              className={`h-4 w-4 ${loading ? "animate-spin" : ""}`}
              aria-hidden="true"
            />
            <span>Refresh</span>
          </Button>
        }
      />

      <div className="grid gap-4 sm:grid-cols-3">
        <StatCard
          icon={Users}
          title="Total Officers"
          value={totalElements}
          description="Matching roster entries"
        />
        <StatCard
          icon={ShieldCheck}
          title="Active Officers"
          value={activeCount}
          description="On current page"
        />
        <StatCard
          icon={BadgeAlert}
          title="Pending Officers"
          value={pendingCount}
          description="On current page"
        />
      </div>

      <SectionPanel
        title="Search &amp; Filter Roster"
        description="Filter officers by keyword, account status, and sort order."
        actions={
          <div className="flex flex-wrap gap-2">
            <Button type="button" size="sm" onClick={applyFilters}>
              <Filter className="h-4 w-4" aria-hidden="true" />
              <span>Apply</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={resetFilters}
            >
              <X className="h-4 w-4" aria-hidden="true" />
              <span>Clear</span>
            </Button>
          </div>
        }
      >
        <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-12">
          <div className="space-y-1 lg:col-span-5">
            <label
              htmlFor="admin-officers-search"
              className="text-xs font-medium text-muted-foreground"
            >
              Search
            </label>
            <div className="relative">
              <Search
                className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
                aria-hidden="true"
              />
              <Input
                id="admin-officers-search"
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
                placeholder="Search name, email, mobile, designation..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="admin-officers-status"
              className="text-xs font-medium text-muted-foreground"
            >
              Account Status
            </label>
            <Select
              value={accountStatus}
              onValueChange={(val) => {
                setAccountStatus(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="admin-officers-status">
                <SelectValue placeholder="All" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Statuses</SelectItem>
                <SelectItem value="ACTIVE">Active</SelectItem>
                <SelectItem value="PENDING">Pending</SelectItem>
                <SelectItem value="INACTIVE">Inactive</SelectItem>
                <SelectItem value="BLOCKED">Blocked</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-3">
            <label
              htmlFor="admin-officers-sort-by"
              className="text-xs font-medium text-muted-foreground"
            >
              Sort By
            </label>
            <Select
              value={sortBy}
              onValueChange={(val) => {
                setSortBy(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="admin-officers-sort-by">
                <SelectValue placeholder="Sort by" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="createdAt">Joining Date</SelectItem>
                <SelectItem value="lastLoginAt">Last Login</SelectItem>
                <SelectItem value="name">Name</SelectItem>
                <SelectItem value="employeeId">Employee ID</SelectItem>
                <SelectItem value="accountStatusType">Account Status</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="admin-officers-sort-dir"
              className="text-xs font-medium text-muted-foreground"
            >
              Direction
            </label>
            <Select
              value={sortDir}
              onValueChange={(val) => {
                setSortDir(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="admin-officers-sort-dir">
                <SelectValue placeholder="Direction" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="desc">Descending</SelectItem>
                <SelectItem value="asc">Ascending</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>
      </SectionPanel>

      {loading ? (
        <div className="space-y-3">
          <Skeleton className="h-16 w-full" />
          <Skeleton className="h-24 w-full" />
          <Skeleton className="h-24 w-full" />
        </div>
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Failed to load officers</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={fetchOfficers}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      ) : officers.length === 0 ? (
        <EmptyState
          icon={UserCog}
          title="No officers found"
          description="Try changing your search query or status filters."
          action={
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={resetFilters}
            >
              Reset Filters
            </Button>
          }
        />
      ) : (
        <SectionPanel
          title="Officer Roster"
          description={`Page ${currentPage + 1} of ${totalPages || 1}`}
        >
          {/* Desktop Table */}
          <div className="hidden md:block">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Officer</TableHead>
                  <TableHead>Employee ID</TableHead>
                  <TableHead>Designation</TableHead>
                  <TableHead>Contact</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Last Login</TableHead>
                  <TableHead className="text-right">Details</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {officers.map((officer) => (
                  <TableRow key={officer.id}>
                    <TableCell>
                      <p className="font-semibold text-foreground">
                        {officer.name || "Unnamed Officer"}
                      </p>
                      <p className="text-xs text-muted-foreground">
                        {officer.departmentName || "—"}
                      </p>
                    </TableCell>
                    <TableCell className="font-mono text-xs">
                      {officer.employeeId || "—"}
                    </TableCell>
                    <TableCell>{officer.designation || "—"}</TableCell>
                    <TableCell className="text-xs">
                      <p>{officer.officialEmail || "—"}</p>
                      <p className="text-muted-foreground">
                        {officer.officeMobile || "—"}
                      </p>
                    </TableCell>
                    <TableCell>
                      <AccountStatusBadge status={officer.accountStatus} />
                    </TableCell>
                    <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                      {formatDate(officer.lastLoginAt)}
                    </TableCell>
                    <TableCell className="text-right">
                      <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => setSelectedOfficer(officer)}
                      >
                        <Eye className="h-4 w-4" aria-hidden="true" />
                        <span>View</span>
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>

          {/* Mobile Cards */}
          <div className="space-y-3 md:hidden">
            {officers.map((officer) => (
              <div
                key={officer.id}
                className="rounded-md border border-border bg-background p-4"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <h3 className="text-sm font-semibold text-foreground">
                    {officer.name || "Unnamed Officer"}
                  </h3>
                  <AccountStatusBadge status={officer.accountStatus} />
                </div>

                <div className="mt-2.5 space-y-1 text-xs text-muted-foreground">
                  <p className="flex items-center gap-1.5">
                    <BadgeInfo className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Employee ID: {officer.employeeId || "—"}</span>
                  </p>
                  <p className="flex items-center gap-1.5">
                    <BriefcaseBusiness
                      className="h-3.5 w-3.5"
                      aria-hidden="true"
                    />
                    <span>Designation: {officer.designation || "—"}</span>
                  </p>
                  <p className="flex items-center gap-1.5">
                    <Mail className="h-3.5 w-3.5" aria-hidden="true" />
                    <span className="break-all">
                      {officer.officialEmail || "—"}
                    </span>
                  </p>
                  <p className="flex items-center gap-1.5">
                    <Phone className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>{officer.officeMobile || "—"}</span>
                  </p>
                </div>

                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  className="mt-3 w-full"
                  onClick={() => setSelectedOfficer(officer)}
                >
                  <Eye className="h-4 w-4" aria-hidden="true" />
                  <span>View Officer Profile</span>
                </Button>
              </div>
            ))}
          </div>

          {/* Pagination */}
          <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-border pt-4">
            <p className="text-xs text-muted-foreground sm:text-sm">
              Showing page{" "}
              <span className="font-semibold text-foreground">
                {currentPage + 1}
              </span>{" "}
              of{" "}
              <span className="font-semibold text-foreground">
                {totalPages || 1}
              </span>
            </p>
            <div className="flex items-center gap-2">
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={page === 0 || loading}
                onClick={() => setPage((prev) => Math.max(prev - 1, 0))}
              >
                <ChevronLeft className="h-4 w-4" aria-hidden="true" />
                <span>Prev</span>
              </Button>
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={page + 1 >= totalPages || loading}
                onClick={() => setPage((prev) => prev + 1)}
              >
                <span>Next</span>
                <ChevronRight className="h-4 w-4" aria-hidden="true" />
              </Button>
            </div>
          </div>
        </SectionPanel>
      )}

      {/* Officer Detail Dialog (avoids dead /admin/officers/:id link) */}
      <Dialog
        open={Boolean(selectedOfficer)}
        onOpenChange={(open) => {
          if (!open) setSelectedOfficer(null);
        }}
      >
        <DialogContent className="max-w-xl">
          <DialogHeader>
            <DialogTitle>
              {selectedOfficer?.name || "Officer Details"}
            </DialogTitle>
            <DialogDescription>
              Profile and assignment scope metadata for this department officer.
            </DialogDescription>
          </DialogHeader>

          {selectedOfficer ? (
            <div className="grid gap-3 sm:grid-cols-2">
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Account Status
                </span>
                <div className="mt-1">
                  <AccountStatusBadge status={selectedOfficer.accountStatus} />
                </div>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Employee ID
                </span>
                <p className="mt-1 font-mono text-sm font-medium text-foreground">
                  {selectedOfficer.employeeId || "—"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Designation
                </span>
                <p className="mt-1 text-sm font-medium text-foreground">
                  {selectedOfficer.designation || "—"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Department
                </span>
                <p className="mt-1 text-sm font-medium text-foreground">
                  {selectedOfficer.departmentName || "—"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Official Email
                </span>
                <p className="mt-1 break-all text-sm font-medium text-foreground">
                  {selectedOfficer.officialEmail || "—"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Office Mobile
                </span>
                <p className="mt-1 text-sm font-medium text-foreground">
                  {selectedOfficer.officeMobile || "—"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3 sm:col-span-2">
                <span className="text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  Office Address
                </span>
                <p className="mt-1 text-sm font-medium text-foreground">
                  {selectedOfficer.officeAddress || "—"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  <CalendarDays className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Joining Date</span>
                </div>
                <p className="mt-1 text-xs font-medium text-foreground">
                  {formatDate(selectedOfficer.joiningDate)}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
                  <Clock3 className="h-3.5 w-3.5" aria-hidden="true" />
                  <span>Last Login</span>
                </div>
                <p className="mt-1 text-xs font-medium text-foreground">
                  {formatDate(selectedOfficer.lastLoginAt)}
                </p>
              </div>
            </div>
          ) : null}
        </DialogContent>
      </Dialog>
    </div>
  );
}
