import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  ArrowRight,
  CalendarDays,
  ClipboardList,
  FilePlus2,
  MapPin,
  RefreshCw,
} from "lucide-react";
import { Button } from "@/components/ui/button";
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
import SearchComplaints from "@/components/SearchComplaints";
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
import { getMyComplaints } from "@/services/complaintService";
import { formatDate } from "@/utils/formatDate";

export default function MyComplaints() {
  const [allComplaints, setAllComplaints] = useState([]);
  const [searchResults, setSearchResults] = useState(null);
  const [loading, setLoading] = useState(true);
  const [searching, setSearching] = useState(false);
  const [error, setError] = useState("");
  const [statusFilter, setStatusFilter] = useState("ALL");
  const [priorityFilter, setPriorityFilter] = useState("ALL");

  const fetchComplaints = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const data = await getMyComplaints();
      setAllComplaints(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(
        typeof err === "string"
          ? err
          : err?.message || "Failed to load your complaints."
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchComplaints();
  }, [fetchComplaints]);

  const activeList = searchResults !== null ? searchResults : allComplaints;

  const filteredComplaints = useMemo(() => {
    return activeList.filter((item) => {
      const statusOk =
        statusFilter === "ALL" ||
        String(item?.status || "").toUpperCase() === statusFilter;
      const priorityOk =
        priorityFilter === "ALL" ||
        String(item?.priority || "").toUpperCase() === priorityFilter;
      return statusOk && priorityOk;
    });
  }, [activeList, statusFilter, priorityFilter]);

  const handleSearchResults = useCallback((data) => {
    if (data === null) {
      setSearchResults(null);
      return;
    }
    setSearchResults(Array.isArray(data?.content) ? data.content : []);
  }, []);

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Citizen Records"
        title="My Complaints"
        description="Search, filter, and track complaints submitted from your citizen account."
        actions={
          <>
            <Button asChild size="sm">
              <Link to="/complaint">
                <FilePlus2 className="h-4 w-4" aria-hidden="true" />
                <span>File Complaint</span>
              </Link>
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
          </>
        }
      />

      <SectionPanel
        title="Search &amp; Filters"
        description="Filter your complaint records by keyword, status, or priority."
      >
        <div className="space-y-3">
          <SearchComplaints
            onResults={handleSearchResults}
            onLoading={setSearching}
          />

          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            <div className="space-y-1">
              <label
                htmlFor="my-complaints-status-filter"
                className="text-xs font-medium text-muted-foreground"
              >
                Filter by Status
              </label>
              <Select value={statusFilter} onValueChange={setStatusFilter}>
                <SelectTrigger id="my-complaints-status-filter">
                  <SelectValue placeholder="All statuses" />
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

            <div className="space-y-1">
              <label
                htmlFor="my-complaints-priority-filter"
                className="text-xs font-medium text-muted-foreground"
              >
                Filter by Priority
              </label>
              <Select value={priorityFilter} onValueChange={setPriorityFilter}>
                <SelectTrigger id="my-complaints-priority-filter">
                  <SelectValue placeholder="All priorities" />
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

            <div className="flex items-end">
              <Button
                type="button"
                variant="outline"
                size="sm"
                className="h-10 w-full sm:w-auto"
                onClick={() => {
                  setStatusFilter("ALL");
                  setPriorityFilter("ALL");
                }}
                disabled={statusFilter === "ALL" && priorityFilter === "ALL"}
              >
                Reset Filters
              </Button>
            </div>
          </div>
        </div>
      </SectionPanel>

      {loading || searching ? (
        <div className="space-y-3">
          <Skeleton className="h-16 w-full" />
          <Skeleton className="h-24 w-full" />
          <Skeleton className="h-24 w-full" />
        </div>
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load complaints</AlertTitle>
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
      ) : filteredComplaints.length === 0 ? (
        <EmptyState
          icon={ClipboardList}
          title="No complaints found"
          description={
            activeList.length === 0
              ? "You have not submitted any complaints yet. Once you register a complaint, it will appear here."
              : "No complaints match your current search or filter selection."
          }
          action={
            activeList.length === 0 ? (
              <Button asChild size="sm">
                <Link to="/complaint">
                  <span>File Complaint</span>
                  <ArrowRight className="h-4 w-4" aria-hidden="true" />
                </Link>
              </Button>
            ) : (
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => {
                  setStatusFilter("ALL");
                  setPriorityFilter("ALL");
                }}
              >
                Clear Filters
              </Button>
            )
          }
        />
      ) : (
        <SectionPanel
          title="Complaint Records"
          description={`Showing ${filteredComplaints.length} complaint${
            filteredComplaints.length === 1 ? "" : "s"
          }`}
        >
          {/* Desktop Responsive Table */}
          <div className="hidden md:block">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Complaint ID</TableHead>
                  <TableHead>Issue &amp; Location</TableHead>
                  <TableHead>Department &amp; Category</TableHead>
                  <TableHead>Status</TableHead>
                  <TableHead>Priority</TableHead>
                  <TableHead>Submitted</TableHead>
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {filteredComplaints.map((item) => (
                  <TableRow key={item.complaintId}>
                    <TableCell className="whitespace-nowrap font-mono text-xs font-semibold">
                      {item.complaintId}
                    </TableCell>
                    <TableCell className="max-w-xs">
                      <p className="font-semibold text-foreground">
                        {item.title}
                      </p>
                      {item.description ? (
                        <p className="mt-0.5 line-clamp-1 text-xs text-muted-foreground">
                          {item.description}
                        </p>
                      ) : null}
                      {item.locationHint ? (
                        <p className="mt-1 inline-flex items-center gap-1 text-xs text-muted-foreground">
                          <MapPin className="h-3 w-3 shrink-0" aria-hidden="true" />
                          <span className="truncate">{item.locationHint}</span>
                        </p>
                      ) : null}
                    </TableCell>
                    <TableCell>
                      <p className="text-sm font-medium text-foreground">
                        {item.department || "Unassigned"}
                      </p>
                      {item.category ? (
                        <p className="text-xs text-muted-foreground">
                          <CategoryLabel category={item.category} />
                        </p>
                      ) : null}
                    </TableCell>
                    <TableCell>
                      <StatusBadge status={item.status} />
                    </TableCell>
                    <TableCell>
                      {item.priority ? (
                        <PriorityBadge priority={item.priority} />
                      ) : (
                        <span className="text-xs text-muted-foreground">-</span>
                      )}
                    </TableCell>
                    <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                      {item.createdAt ? formatDate(item.createdAt) : "-"}
                    </TableCell>
                    <TableCell className="text-right">
                      <div className="inline-flex items-center gap-1.5">
                        <Button asChild variant="outline" size="sm">
                          <Link to={`/citizen/complaints/${item.complaintId}`}>
                            Details
                          </Link>
                        </Button>
                        <Button asChild variant="secondary" size="sm">
                          <Link to={`/citizen/complaints/${item.complaintId}/track`}>
                            Track
                          </Link>
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </div>

          {/* Mobile Structured Cards */}
          <div className="space-y-3 md:hidden">
            {filteredComplaints.map((item) => (
              <div
                key={item.complaintId}
                className="rounded-md border border-border bg-background p-4"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="font-mono text-xs font-semibold text-muted-foreground">
                    {item.complaintId}
                  </span>
                  <StatusBadge status={item.status} />
                </div>

                <h3 className="mt-2 text-base font-semibold text-foreground">
                  {item.title}
                </h3>

                {item.description ? (
                  <p className="mt-1 line-clamp-2 text-sm text-muted-foreground">
                    {item.description}
                  </p>
                ) : null}

                <div className="mt-3 flex flex-wrap items-center gap-1.5">
                  {item.priority ? (
                    <PriorityBadge priority={item.priority} />
                  ) : null}
                  {item.category ? (
                    <CategoryLabel category={item.category} asBadge />
                  ) : null}
                </div>

                <div className="mt-3 space-y-1 text-xs text-muted-foreground">
                  <p>
                    Department:{" "}
                    <span className="font-medium text-foreground">
                      {item.department || "Unassigned"}
                    </span>
                  </p>
                  <p className="inline-flex items-center gap-1">
                    <CalendarDays className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>
                      {item.createdAt ? formatDate(item.createdAt) : "-"}
                    </span>
                  </p>
                  {item.locationHint ? (
                    <p className="flex items-start gap-1">
                      <MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                      <span>{item.locationHint}</span>
                    </p>
                  ) : null}
                </div>

                <div className="mt-3 flex gap-2 border-t border-border pt-3">
                  <Button asChild variant="outline" size="sm" className="flex-1">
                    <Link to={`/citizen/complaints/${item.complaintId}`}>
                      Details
                    </Link>
                  </Button>
                  <Button asChild variant="secondary" size="sm" className="flex-1">
                    <Link to={`/citizen/complaints/${item.complaintId}/track`}>
                      Track
                    </Link>
                  </Button>
                </div>
              </div>
            ))}
          </div>
        </SectionPanel>
      )}
    </div>
  );
}
