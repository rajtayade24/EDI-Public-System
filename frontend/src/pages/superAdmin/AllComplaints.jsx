import React, { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  Calendar,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  ExternalLink,
  Filter,
  RefreshCcw,
  RotateCcw,
  Search,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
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
import { getAllComplaints } from "@/services/complaintService";
import { formatDate } from "@/utils/formatDate";

const assignmentVariants = {
  PENDING: "warning",
  ACCEPTED: "success",
  REASSIGNED: "info",
  REJECTED: "destructive",
};

const emptyPage = {
  content: [],
  totalPages: 0,
  totalElements: 0,
  number: 0,
  size: 10,
};

function resolveDepartmentName(department) {
  if (!department) return "Unassigned";
  if (typeof department === "object") {
    return department.name || department.departmentName || "Department";
  }
  return String(department);
}

function AllComplaintsLoadingState() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <Skeleton key={i} className="h-20 w-full rounded-md" />
      ))}
    </div>
  );
}

export default function AllComplaints() {
  const [complaintsData, setComplaintsData] = useState(emptyPage);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [priority, setPriority] = useState("");
  const [complaintStatus, setComplaintStatus] = useState("");
  const [assignmentStatus, setAssignmentStatus] = useState("");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sortBy, setSortBy] = useState("assignedAt");
  const [sortDir, setSortDir] = useState("desc");
  const [reloadKey, setReloadKey] = useState(0);

  const fetchComplaints = useCallback(async () => {
    try {
      setLoading(true);
      setError("");

      const params = {
        search: search.trim() || undefined,
        priority: priority || undefined,
        status: complaintStatus || undefined,
        assignmentStatus: assignmentStatus || undefined,
        page,
        size,
        sortBy,
        sortDir,
      };

      const data = await getAllComplaints(params);
      setComplaintsData(data || emptyPage);
    } catch (err) {
      setError(err?.message || "Failed to load complaints");
      setComplaintsData(emptyPage);
    } finally {
      setLoading(false);
    }
  }, [search, priority, complaintStatus, assignmentStatus, page, size, sortBy, sortDir]);

  useEffect(() => {
    fetchComplaints();
  }, [page, size, sortBy, sortDir, reloadKey, fetchComplaints]);

  const applyFilters = (e) => {
    if (e) e.preventDefault();
    setPage(0);
    setReloadKey((k) => k + 1);
  };

  const resetFilters = () => {
    setSearch("");
    setPriority("");
    setComplaintStatus("");
    setAssignmentStatus("");
    setPage(0);
    setSize(10);
    setSortBy("assignedAt");
    setSortDir("desc");
    setReloadKey((k) => k + 1);
  };

  const complaints = complaintsData?.content ?? [];
  const pageInfo = complaintsData?.page || complaintsData;
  const totalPages = pageInfo?.totalPages ?? 0;
  const currentPage = pageInfo?.number ?? 0;
  const totalElements = pageInfo?.totalElements ?? complaints.length;

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="All Complaints"
        description="Browse and filter complaints across all departments, priorities, and assignment states."
        actions={
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => setReloadKey((k) => k + 1)}
            disabled={loading}
          >
            <RefreshCcw
              className={`h-4 w-4 ${loading ? "animate-spin" : ""}`}
              aria-hidden="true"
            />
            <span>Refresh</span>
          </Button>
        }
      />

      <div className="grid gap-4 sm:grid-cols-3">
        <StatCard
          icon={ClipboardList}
          title="Total Matching"
          value={totalElements}
          description="Complaints matching active filters"
        />
        <StatCard
          icon={Calendar}
          title="Current Page"
          value={`${currentPage + 1} / ${totalPages || 1}`}
          description="Active result page"
        />
        <StatCard
          icon={Filter}
          title="Rows Per Page"
          value={size}
          description="Configured page size"
        />
      </div>

      <SectionPanel
        title="Search & Filters"
        description="Filter portal complaints by keyword, priority, complaint status, assignment status, or sort order."
      >
        <form
          onSubmit={applyFilters}
          className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4"
        >
          <div className="space-y-1.5 sm:col-span-2">
            <label
              htmlFor="sa-complaints-search"
              className="block text-sm font-medium text-foreground"
            >
              Search
            </label>
            <div className="relative">
              <Search
                className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
                aria-hidden="true"
              />
              <Input
                id="sa-complaints-search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search title, complaint ID, or description..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-complaints-priority"
              className="block text-sm font-medium text-foreground"
            >
              Priority
            </label>
            <select
              id="sa-complaints-priority"
              value={priority}
              onChange={(e) => setPriority(e.target.value)}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="">All priorities</option>
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-complaints-status"
              className="block text-sm font-medium text-foreground"
            >
              Complaint Status
            </label>
            <select
              id="sa-complaints-status"
              value={complaintStatus}
              onChange={(e) => setComplaintStatus(e.target.value)}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="">All statuses</option>
              <option value="PENDING">Pending</option>
              <option value="UNDER_REVIEW">Under Review</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="RESOLVED">Resolved</option>
              <option value="REJECTED">Rejected</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-complaints-assignment"
              className="block text-sm font-medium text-foreground"
            >
              Assignment Status
            </label>
            <select
              id="sa-complaints-assignment"
              value={assignmentStatus}
              onChange={(e) => setAssignmentStatus(e.target.value)}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="">All assignments</option>
              <option value="PENDING">Pending</option>
              <option value="ACCEPTED">Accepted</option>
              <option value="REASSIGNED">Reassigned</option>
              <option value="REJECTED">Rejected</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-complaints-sortby"
              className="block text-sm font-medium text-foreground"
            >
              Sort By
            </label>
            <select
              id="sa-complaints-sortby"
              value={sortBy}
              onChange={(e) => {
                setSortBy(e.target.value);
                setPage(0);
              }}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="assignedAt">Assigned At</option>
              <option value="dueAt">Due At</option>
              <option value="acceptedAt">Accepted At</option>
              <option value="closedAt">Closed At</option>
              <option value="assignmentStatus">Assignment Status</option>
              <option value="assignmentType">Assignment Type</option>
              <option value="matchScore">Match Score</option>
              <option value="id">ID</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-complaints-sortdir"
              className="block text-sm font-medium text-foreground"
            >
              Sort Direction
            </label>
            <select
              id="sa-complaints-sortdir"
              value={sortDir}
              onChange={(e) => {
                setSortDir(e.target.value);
                setPage(0);
              }}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="desc">Newest / Descending</option>
              <option value="asc">Oldest / Ascending</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-complaints-size"
              className="block text-sm font-medium text-foreground"
            >
              Rows Per Page
            </label>
            <select
              id="sa-complaints-size"
              value={size}
              onChange={(e) => {
                setSize(Number(e.target.value));
                setPage(0);
              }}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value={10}>10</option>
              <option value={20}>20</option>
              <option value={50}>50</option>
            </select>
          </div>

          <div className="flex flex-wrap items-end gap-2 sm:col-span-2 lg:col-span-4">
            <Button type="submit" size="sm">
              <Filter className="h-4 w-4" aria-hidden="true" />
              <span>Apply Filters</span>
            </Button>
            <Button type="button" variant="outline" size="sm" onClick={resetFilters}>
              <RotateCcw className="h-4 w-4" aria-hidden="true" />
              <span>Clear Filters</span>
            </Button>
          </div>
        </form>
      </SectionPanel>

      <SectionPanel
        title="Complaint Register"
        description={`Showing ${complaints.length} record${complaints.length === 1 ? "" : "s"} on page ${currentPage + 1} of ${totalPages || 1}.`}
      >
        {loading ? (
          <AllComplaintsLoadingState />
        ) : error ? (
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" aria-hidden="true" />
            <AlertTitle>Failed to load complaints</AlertTitle>
            <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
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
            title="No complaints found"
            description="No records matched your current filter selection."
            action={
              <Button type="button" variant="outline" size="sm" onClick={resetFilters}>
                Reset Filters
              </Button>
            }
          />
        ) : (
          <>
            <div className="hidden overflow-x-auto md:block">
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Complaint</TableHead>
                    <TableHead>Department &amp; Category</TableHead>
                    <TableHead>Citizen / Officer</TableHead>
                    <TableHead>Status</TableHead>
                    <TableHead>Priority</TableHead>
                    <TableHead>Assigned</TableHead>
                    <TableHead className="text-right">Action</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {complaints.map((item) => (
                    <TableRow key={item.complaintId || item.id}>
                      <TableCell className="max-w-[260px]">
                        <p className="font-mono text-xs text-muted-foreground">
                          {item.complaintId || "N/A"}
                        </p>
                        <p className="mt-0.5 line-clamp-1 font-medium text-foreground">
                          {item.title || "Untitled complaint"}
                        </p>
                        {item.locationHint ? (
                          <p className="mt-0.5 line-clamp-1 text-xs text-muted-foreground">
                            {item.locationHint}
                          </p>
                        ) : null}
                      </TableCell>
                      <TableCell>
                        <p className="text-sm font-medium text-foreground">
                          {resolveDepartmentName(item.department)}
                        </p>
                        {item.category ? (
                          <CategoryLabel
                            category={item.category}
                            className="text-xs text-muted-foreground"
                          />
                        ) : null}
                      </TableCell>
                      <TableCell className="text-xs text-muted-foreground">
                        <p>
                          <span className="font-medium text-foreground">Citizen:</span>{" "}
                          {item?.citizen?.name || item.citizenName || "N/A"}
                        </p>
                        <p className="mt-0.5">
                          <span className="font-medium text-foreground">Officer:</span>{" "}
                          {item?.officer?.name || item.officerName || "Unassigned"}
                        </p>
                      </TableCell>
                      <TableCell>
                        <div className="flex flex-col items-start gap-1">
                          <StatusBadge status={item.status} />
                          {item.assignmentStatus ? (
                            <Badge
                              variant={
                                assignmentVariants[item.assignmentStatus] || "neutral"
                              }
                            >
                              {item.assignmentStatus}
                            </Badge>
                          ) : null}
                        </div>
                      </TableCell>
                      <TableCell>
                        <PriorityBadge priority={item.priority} />
                      </TableCell>
                      <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                        {formatDate(item.assignedAt || item.createdAt)}
                      </TableCell>
                      <TableCell className="text-right">
                        {item.complaintId ? (
                          <Button asChild variant="outline" size="sm">
                            <Link to={`/super-admin/complaints/${item.complaintId}`}>
                              <span>Inspect</span>
                              <ExternalLink className="h-3.5 w-3.5" aria-hidden="true" />
                            </Link>
                          </Button>
                        ) : null}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </div>

            <div className="grid gap-3 md:hidden">
              {complaints.map((item) => (
                <div
                  key={item.complaintId || item.id}
                  className="rounded-md border border-border bg-background p-4"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <span className="font-mono text-xs text-muted-foreground">
                      {item.complaintId || "N/A"}
                    </span>
                    <StatusBadge status={item.status} />
                  </div>
                  <h3 className="mt-1.5 font-semibold text-foreground">
                    {item.title || "Untitled complaint"}
                  </h3>
                  <p className="mt-1 line-clamp-2 text-xs text-muted-foreground">
                    {item.description || "No description provided."}
                  </p>

                  <div className="mt-3 flex flex-wrap gap-2">
                    <PriorityBadge priority={item.priority} />
                    {item.assignmentStatus ? (
                      <Badge
                        variant={
                          assignmentVariants[item.assignmentStatus] || "neutral"
                        }
                      >
                        {item.assignmentStatus}
                      </Badge>
                    ) : null}
                    <Badge variant="neutral">
                      {resolveDepartmentName(item.department)}
                    </Badge>
                  </div>

                  <div className="mt-3 space-y-1 border-t border-border pt-2.5 text-xs text-muted-foreground">
                    <p>
                      Citizen: {item?.citizen?.name || item.citizenName || "N/A"} | Officer:{" "}
                      {item?.officer?.name || item.officerName || "Unassigned"}
                    </p>
                    <p>Assigned: {formatDate(item.assignedAt || item.createdAt)}</p>
                  </div>

                  {item.complaintId ? (
                    <div className="mt-3">
                      <Button asChild variant="outline" size="sm" className="w-full">
                        <Link to={`/super-admin/complaints/${item.complaintId}`}>
                          Inspect Complaint
                        </Link>
                      </Button>
                    </div>
                  ) : null}
                </div>
              ))}
            </div>

            <div className="mt-5 flex flex-col gap-3 border-t border-border pt-4 sm:flex-row sm:items-center sm:justify-between">
              <p className="text-sm text-muted-foreground">
                Page <span className="font-medium text-foreground">{currentPage + 1}</span>{" "}
                of <span className="font-medium text-foreground">{totalPages || 1}</span>{" "}
                ({totalElements} total)
              </p>

              <div className="flex items-center gap-2">
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => setPage((p) => Math.max(p - 1, 0))}
                  disabled={page === 0 || loading}
                >
                  <ChevronLeft className="h-4 w-4" aria-hidden="true" />
                  <span>Previous</span>
                </Button>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => setPage((p) => p + 1)}
                  disabled={page + 1 >= totalPages || loading}
                >
                  <span>Next</span>
                  <ChevronRight className="h-4 w-4" aria-hidden="true" />
                </Button>
              </div>
            </div>
          </>
        )}
      </SectionPanel>
    </div>
  );
}
