import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  BadgeCheck,
  Building2,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  Clock3,
  Eye,
  MapPin,
  RefreshCw,
  Search,
  User,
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
import StatCard from "@/components/StatCard";
import {
  CategoryLabel,
  EmptyState,
  PageHeading,
  PriorityBadge,
  SectionPanel,
  StatusBadge,
} from "@/components/common";
import {
  COMPLAINT_PRIORITY_OPTIONS,
  COMPLAINT_STATUS_OPTIONS,
} from "@/constants/complaintEnums";
import { getAssignedToMeForRole } from "@/services/complaintService";
import { formatDate } from "@/utils/formatDate";
import useAuthStore from "@/store/useAuthStore";

const ASSIGNMENT_STATUS_OPTIONS = [
  { value: "PENDING", label: "Pending" },
  { value: "ACCEPTED", label: "Accepted" },
  { value: "REASSIGNED", label: "Reassigned" },
  { value: "REJECTED", label: "Rejected" },
];

function AssignmentStatusBadge({ status }) {
  const key = String(status || "").toUpperCase();
  const variantMap = {
    ACCEPTED: "success",
    PENDING: "warning",
    REASSIGNED: "info",
    REJECTED: "destructive",
  };
  const labelMap = {
    ACCEPTED: "Accepted",
    PENDING: "Pending",
    REASSIGNED: "Reassigned",
    REJECTED: "Rejected",
  };
  return (
    <Badge variant={variantMap[key] || "neutral"} data-assignment-status={status}>
      {labelMap[key] || status || "—"}
    </Badge>
  );
}

function getFullName(user) {
  if (!user) return "—";
  const parts = [user.firstName, user.middleName, user.lastName].filter(Boolean);
  return parts.length ? parts.join(" ") : user.name || "—";
}

function getRouteBase(role) {
  switch ((role || "").toUpperCase()) {
    case "OFFICER":
      return "/officer";
    case "DEPARTMENT_ADMIN":
      return "/admin";
    case "SUPER_ADMIN":
      return "/super-admin";
    default:
      return "";
  }
}

function getComplaintPath(role, complaintId) {
  return `${getRouteBase(role)}/complaints/${complaintId}`;
}

function getCitizenName(item) {
  return (
    item?.citizen?.name ||
    item?.citizenName ||
    getFullName(item?.user) ||
    item?.user?.firstName ||
    "—"
  );
}

export default function AssignedComplaints({ embedded = false }) {
  const userRole = (useAuthStore((s) => s.user?.role) || "").toUpperCase();

  const [complaints, setComplaints] = useState([]);
  const [search, setSearch] = useState("");
  const [priority, setPriority] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [assignmentStatus, setAssignmentStatus] = useState("ALL");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  const [sortBy, setSortBy] = useState("assignedAt");
  const [sortDir, setSortDir] = useState("desc");

  const fetchComplaints = useCallback(async () => {
    if (!userRole) return;
    try {
      setLoading(true);
      setError("");

      const data = await getAssignedToMeForRole(
        {
          search,
          priority: priority !== "ALL" ? priority : "",
          status: status !== "ALL" ? status : "",
          assignmentStatus:
            assignmentStatus !== "ALL" ? assignmentStatus : "",
          page,
          size,
          sortBy,
          sortDir,
        },
        userRole
      );

      if (Array.isArray(data)) {
        setComplaints(data);
        setTotalPages(1);
        setTotalElements(data.length);
      } else {
        setComplaints(data?.content || []);
        setTotalPages(data?.totalPages || 0);
        setTotalElements(data?.totalElements || 0);
      }
    } catch (err) {
      console.error(err);
      setError(
        typeof err === "string"
          ? err
          : err?.message || "Failed to load assigned complaints."
      );
      setComplaints([]);
      setTotalPages(0);
      setTotalElements(0);
    } finally {
      setLoading(false);
    }
  }, [
    userRole,
    search,
    priority,
    status,
    assignmentStatus,
    page,
    size,
    sortBy,
    sortDir,
  ]);

  useEffect(() => {
    const timer = setTimeout(() => {
      if (userRole) fetchComplaints();
    }, 300);

    return () => clearTimeout(timer);
  }, [fetchComplaints, userRole]);

  const clearFilters = () => {
    setSearch("");
    setPriority("ALL");
    setStatus("ALL");
    setAssignmentStatus("ALL");
    setSortBy("assignedAt");
    setSortDir("desc");
    setPage(0);
  };

  const stats = useMemo(() => {
    const pending = complaints.filter((c) => c.status === "PENDING").length;
    const inProgress = complaints.filter(
      (c) => c.status === "IN_PROGRESS"
    ).length;
    const resolved = complaints.filter((c) => c.status === "RESOLVED").length;
    return { pending, inProgress, resolved };
  }, [complaints]);

  return (
    <div className="space-y-6">
      {!embedded ? (
        <PageHeading
          sectionLabel="Officer Queue"
          title="Assigned Complaints"
          description="Search, filter, and review complaints assigned to your role."
          actions={
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={fetchComplaints}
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
      ) : null}

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard
          icon={ClipboardList}
          title="Matching Total"
          value={loading ? "..." : totalElements}
          description="All matching records"
        />
        <StatCard
          icon={AlertCircle}
          title="Pending"
          value={loading ? "..." : stats.pending}
          description="In current page"
        />
        <StatCard
          icon={Clock3}
          title="In Progress"
          value={loading ? "..." : stats.inProgress}
          description="In current page"
        />
        <StatCard
          icon={BadgeCheck}
          title="Resolved"
          value={loading ? "..." : stats.resolved}
          description="In current page"
        />
      </div>

      <SectionPanel
        title="Search &amp; Filter Controls"
        description={
          loading ? "Loading..." : `${totalElements} matching result(s)`
        }
        actions={
          <div className="flex flex-wrap gap-2">
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={clearFilters}
            >
              <X className="h-4 w-4" aria-hidden="true" />
              <span>Clear</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={fetchComplaints}
              disabled={loading}
            >
              <RefreshCw
                className={`h-4 w-4 ${loading ? "animate-spin" : ""}`}
                aria-hidden="true"
              />
              <span>Refresh</span>
            </Button>
          </div>
        }
      >
        <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-12">
          <div className="space-y-1 lg:col-span-4">
            <label
              htmlFor="officer-search"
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
                id="officer-search"
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
                placeholder="Search ID, title, citizen, location..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="officer-priority"
              className="text-xs font-medium text-muted-foreground"
            >
              Priority
            </label>
            <Select
              value={priority}
              onValueChange={(val) => {
                setPriority(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="officer-priority">
                <SelectValue placeholder="All Priorities" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Priorities</SelectItem>
                {COMPLAINT_PRIORITY_OPTIONS.map((opt) => (
                  <SelectItem key={opt.value} value={opt.value}>
                    {opt.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="officer-status"
              className="text-xs font-medium text-muted-foreground"
            >
              Complaint Status
            </label>
            <Select
              value={status}
              onValueChange={(val) => {
                setStatus(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="officer-status">
                <SelectValue placeholder="All Statuses" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Statuses</SelectItem>
                {COMPLAINT_STATUS_OPTIONS.map((opt) => (
                  <SelectItem key={opt.value} value={opt.value}>
                    {opt.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="officer-assignment-status"
              className="text-xs font-medium text-muted-foreground"
            >
              Assignment Status
            </label>
            <Select
              value={assignmentStatus}
              onValueChange={(val) => {
                setAssignmentStatus(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="officer-assignment-status">
                <SelectValue placeholder="All Assignments" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">All Assignments</SelectItem>
                {ASSIGNMENT_STATUS_OPTIONS.map((opt) => (
                  <SelectItem key={opt.value} value={opt.value}>
                    {opt.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="officer-sort-by"
              className="text-xs font-medium text-muted-foreground"
            >
              Sort Field
            </label>
            <Select
              value={sortBy}
              onValueChange={(val) => {
                setSortBy(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="officer-sort-by">
                <SelectValue placeholder="Sort by" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="assignedAt">Assigned Date</SelectItem>
                <SelectItem value="updatedAt">Updated Date</SelectItem>
                <SelectItem value="complaintId">Complaint ID</SelectItem>
                <SelectItem value="priority">Priority</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="officer-sort-dir"
              className="text-xs font-medium text-muted-foreground"
            >
              Sort Order
            </label>
            <Select
              value={sortDir}
              onValueChange={(val) => {
                setSortDir(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="officer-sort-dir">
                <SelectValue placeholder="Order" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="desc">Newest / Desc</SelectItem>
                <SelectItem value="asc">Oldest / Asc</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="officer-page-size"
              className="text-xs font-medium text-muted-foreground"
            >
              Rows Per Page
            </label>
            <Select
              value={String(size)}
              onValueChange={(val) => {
                setSize(Number(val));
                setPage(0);
              }}
            >
              <SelectTrigger id="officer-page-size">
                <SelectValue placeholder="Page size" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="5">5 rows</SelectItem>
                <SelectItem value="10">10 rows</SelectItem>
                <SelectItem value="20">20 rows</SelectItem>
                <SelectItem value="50">50 rows</SelectItem>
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
          <AlertTitle>Unable to load assigned complaints</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={fetchComplaints}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      ) : complaints.length === 0 ? (
        <EmptyState
          icon={ClipboardList}
          title="No assigned complaints found"
          description="Try resetting filters or clearing search terms to view assigned records."
          action={
            <Button type="button" variant="outline" size="sm" onClick={clearFilters}>
              Reset Filters
            </Button>
          }
        />
      ) : (
        <SectionPanel
          title="Assigned Complaints List"
          description={`Page ${page + 1} of ${totalPages || 1}`}
        >
          {/* Desktop Table */}
          <div className="hidden md:block">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Complaint ID</TableHead>
                  <TableHead>Title &amp; Category</TableHead>
                  <TableHead>Citizen</TableHead>
                  <TableHead>Department</TableHead>
                  <TableHead>Priority</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Assignment</TableHead>
                  <TableHead>Assigned</TableHead>
                  <TableHead className="text-right">Action</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {complaints.map((item, index) => (
                  <TableRow key={item.complaintId ?? index}>
                    <TableCell className="whitespace-nowrap font-mono text-xs font-semibold">
                      {item.complaintId}
                    </TableCell>
                    <TableCell className="max-w-[230px]">
                      <p className="truncate font-semibold text-foreground">
                        {item.title}
                      </p>
                      <p className="mt-0.5 text-xs text-muted-foreground">
                        <CategoryLabel category={item.category} />
                      </p>
                    </TableCell>
                    <TableCell>{getCitizenName(item)}</TableCell>
                    <TableCell className="text-muted-foreground">
                      {item.departmentName || item.department || "—"}
                    </TableCell>
                    <TableCell>
                      <PriorityBadge priority={item.priority} />
                    </TableCell>
                    <TableCell>
                      <StatusBadge status={item.status} />
                    </TableCell>
                    <TableCell>
                      {"assignmentStatus" in item ? (
                        <AssignmentStatusBadge status={item.assignmentStatus} />
                      ) : (
                        "—"
                      )}
                    </TableCell>
                    <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                      {item.assignedAt ? formatDate(item.assignedAt) : "—"}
                    </TableCell>
                    <TableCell className="text-right">
                      <Button asChild variant="outline" size="sm">
                        <Link to={getComplaintPath(userRole, item.complaintId)}>
                          <Eye className="h-4 w-4" aria-hidden="true" />
                          <span>Manage</span>
                        </Link>
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>

          {/* Mobile Cards */}
          <div className="space-y-3 md:hidden">
            {complaints.map((item, index) => (
              <div
                key={item.complaintId ?? index}
                className="rounded-md border border-border bg-background p-4"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-mono text-xs font-semibold text-muted-foreground">
                    {item.complaintId}
                  </span>
                  <StatusBadge status={item.status} />
                </div>

                <h3 className="mt-2 text-sm font-semibold text-foreground">
                  {item.title}
                </h3>

                <div className="mt-2 flex flex-wrap items-center gap-1.5">
                  <PriorityBadge priority={item.priority} />
                  {item.category ? (
                    <CategoryLabel category={item.category} asBadge />
                  ) : null}
                  {"assignmentStatus" in item ? (
                    <AssignmentStatusBadge status={item.assignmentStatus} />
                  ) : null}
                </div>

                <div className="mt-3 space-y-1 text-xs text-muted-foreground">
                  <p className="flex items-center gap-1.5">
                    <User className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                    <span>Citizen: {getCitizenName(item)}</span>
                  </p>
                  <p className="flex items-center gap-1.5">
                    <Building2 className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                    <span>
                      Dept: {item.departmentName || item.department || "—"}
                    </span>
                  </p>
                  {item.locationHint ? (
                    <p className="flex items-start gap-1.5">
                      <MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                      <span>{item.locationHint}</span>
                    </p>
                  ) : null}
                  <p>
                    Assigned: {item.assignedAt ? formatDate(item.assignedAt) : "—"}
                  </p>
                </div>

                <Button asChild variant="outline" size="sm" className="mt-3 w-full">
                  <Link to={getComplaintPath(userRole, item.complaintId)}>
                    <Eye className="h-4 w-4" aria-hidden="true" />
                    <span>Open &amp; Manage</span>
                  </Link>
                </Button>
              </div>
            ))}
          </div>

          {/* Pagination */}
          <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-border pt-4">
            <p className="text-xs text-muted-foreground sm:text-sm">
              Page <span className="font-semibold text-foreground">{page + 1}</span>{" "}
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
                <span>Previous</span>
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
    </div>
  );
}
