import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  BadgeCheck,
  Building2,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  Eye,
  Filter,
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
import { getDepartmentComplaints } from "@/services/complaintService";
import { formatDate } from "@/utils/formatDate";

const emptyPage = {
  content: [],
  totalPages: 0,
  totalElements: 0,
  number: 0,
  size: 10,
};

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
    <Badge variant={variantMap[key] || "neutral"}>
      {labelMap[key] || status || "—"}
    </Badge>
  );
}

export default function DepartmentComplaints() {
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("ALL");
  const [priority, setPriority] = useState("ALL");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sortBy, setSortBy] = useState("createdAt");
  const [sortDir, setSortDir] = useState("desc");

  const [data, setData] = useState(emptyPage);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const fetchComplaints = useCallback(async () => {
    try {
      setLoading(true);
      setError("");

      const res = await getDepartmentComplaints({
        search: search.trim() || undefined,
        status: status !== "ALL" ? status : undefined,
        priority: priority !== "ALL" ? priority : undefined,
        page,
        size,
        sortBy,
        sortDir,
      });

      setData(res || emptyPage);
    } catch (err) {
      setError(
        typeof err === "string"
          ? err
          : err?.message || "Failed to fetch department complaints."
      );
      setData(emptyPage);
    } finally {
      setLoading(false);
    }
  }, [search, status, priority, page, size, sortBy, sortDir]);

  useEffect(() => {
    fetchComplaints();
  }, [fetchComplaints]);

  const complaints = useMemo(() => data?.content ?? [], [data]);
  const totalPages = data?.totalPages ?? 0;
  const currentPage = data?.number ?? 0;
  const totalElements = data?.totalElements ?? 0;

  const stats = useMemo(() => {
    const pending = complaints.filter((c) => c.status === "PENDING").length;
    const resolved = complaints.filter((c) => c.status === "RESOLVED").length;
    return { pending, resolved };
  }, [complaints]);

  const resetFilters = () => {
    setSearch("");
    setStatus("ALL");
    setPriority("ALL");
    setPage(0);
    setSize(10);
    setSortBy("createdAt");
    setSortDir("desc");
  };

  const applyFilters = () => {
    setPage(0);
    fetchComplaints();
  };

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Department Administration"
        title="Department Complaints"
        description="Search, filter, sort, and inspect complaints belonging to your department."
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

      <div className="grid gap-4 sm:grid-cols-3">
        <StatCard
          icon={Building2}
          title="Total Matching"
          value={totalElements}
          description="Across all pages"
        />
        <StatCard
          icon={AlertCircle}
          title="Pending"
          value={stats.pending}
          description="On current page"
        />
        <StatCard
          icon={BadgeCheck}
          title="Resolved"
          value={stats.resolved}
          description="On current page"
        />
      </div>

      <SectionPanel
        title="Search &amp; Filters"
        description="Filter department complaints using backend status and priority enums."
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
          <div className="space-y-1 lg:col-span-4">
            <label
              htmlFor="admin-complaints-search"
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
                id="admin-complaints-search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === "Enter") {
                    e.preventDefault();
                    applyFilters();
                  }
                }}
                placeholder="Search title, complaint ID, description..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="admin-complaints-status"
              className="text-xs font-medium text-muted-foreground"
            >
              Status
            </label>
            <Select
              value={status}
              onValueChange={(val) => {
                setStatus(val);
                setPage(0);
              }}
            >
              <SelectTrigger id="admin-complaints-status">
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
              htmlFor="admin-complaints-priority"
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
              <SelectTrigger id="admin-complaints-priority">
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
              htmlFor="admin-complaints-sort-by"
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
              <SelectTrigger id="admin-complaints-sort-by">
                <SelectValue placeholder="Sort by" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="createdAt">Created At</SelectItem>
                <SelectItem value="updatedAt">Updated At</SelectItem>
                <SelectItem value="priority">Priority</SelectItem>
                <SelectItem value="status">Status</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1 lg:col-span-2">
            <label
              htmlFor="admin-complaints-sort-dir"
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
              <SelectTrigger id="admin-complaints-sort-dir">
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
          <AlertTitle>Failed to load complaints</AlertTitle>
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
          title="No department complaints found"
          description="Try changing the search text or filter options."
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
          title="Department Complaint Records"
          description={`Page ${currentPage + 1} of ${totalPages || 1}`}
        >
          {/* Desktop Table */}
          <div className="hidden md:block">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Complaint ID</TableHead>
                  <TableHead>Title &amp; Category</TableHead>
                  <TableHead>Citizen</TableHead>
                  <TableHead>Officer</TableHead>
                  <TableHead>Department</TableHead>
                  <TableHead>Priority</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Assignment</TableHead>
                  <TableHead>Created</TableHead>
                  <TableHead className="text-right">Action</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {complaints.map((item, index) => (
                  <TableRow key={item.complaintId || index}>
                    <TableCell className="whitespace-nowrap font-mono text-xs font-semibold">
                      {item.complaintId}
                    </TableCell>
                    <TableCell className="max-w-[220px]">
                      <p className="truncate font-semibold text-foreground">
                        {item.title}
                      </p>
                      <p className="mt-0.5 text-xs text-muted-foreground">
                        <CategoryLabel category={item.category} />
                      </p>
                    </TableCell>
                    <TableCell>{item.citizen?.name || "—"}</TableCell>
                    <TableCell className="text-muted-foreground">
                      {item.officer?.name || "Unassigned"}
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      {item.department?.name || "—"}
                    </TableCell>
                    <TableCell>
                      <PriorityBadge priority={item.priority} />
                    </TableCell>
                    <TableCell>
                      <StatusBadge status={item.status} />
                    </TableCell>
                    <TableCell>
                      <AssignmentStatusBadge status={item.assignmentStatus} />
                    </TableCell>
                    <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                      {formatDate(item.createdAt)}
                    </TableCell>
                    <TableCell className="text-right">
                      <Button asChild variant="outline" size="sm">
                        <Link to={`/admin/complaints/${item.complaintId}`}>
                          <Eye className="h-4 w-4" aria-hidden="true" />
                          <span>View</span>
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
                key={item.complaintId || index}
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
                  <AssignmentStatusBadge status={item.assignmentStatus} />
                </div>

                <div className="mt-3 space-y-1 text-xs text-muted-foreground">
                  <p className="flex items-center gap-1.5">
                    <User className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                    <span>Citizen: {item.citizen?.name || "—"}</span>
                  </p>
                  <p className="flex items-center gap-1.5">
                    <Building2 className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                    <span>
                      Officer: {item.officer?.name || "Unassigned"}
                    </span>
                  </p>
                  {item.locationHint ? (
                    <p className="flex items-start gap-1.5">
                      <MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                      <span>{item.locationHint}</span>
                    </p>
                  ) : null}
                  <p>Created: {formatDate(item.createdAt)}</p>
                </div>

                <Button asChild variant="outline" size="sm" className="mt-3 w-full">
                  <Link to={`/admin/complaints/${item.complaintId}`}>
                    <Eye className="h-4 w-4" aria-hidden="true" />
                    <span>View Details</span>
                  </Link>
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
    </div>
  );
}
