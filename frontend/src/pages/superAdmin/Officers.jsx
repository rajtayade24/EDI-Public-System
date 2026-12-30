import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  BadgeAlert,
  Building2,
  ChevronLeft,
  ChevronRight,
  Eye,
  Filter,
  RefreshCcw,
  RotateCcw,
  Search,
  Users,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import StatCard from "@/components/StatCard";
import { EmptyState, PageHeading, SectionPanel } from "@/components/common";
import { getAllOfficers } from "@/services/officerService";

const accountStatusVariants = {
  ACTIVE: "success",
  PENDING: "warning",
  INACTIVE: "neutral",
  BLOCKED: "destructive",
};

const emptyOfficersPage = {
  content: [],
  totalPages: 0,
  totalElements: 0,
  number: 0,
  size: 10,
};

function getOfficerName(officer) {
  return (
    officer?.name ||
    [officer?.firstName, officer?.middleName, officer?.lastName]
      .filter(Boolean)
      .join(" ") ||
    "Unnamed Officer"
  );
}

function getOfficerEmail(officer) {
  return officer?.officialEmail || officer?.email || "N/A";
}

function getOfficerMobile(officer) {
  return officer?.officeMobile || officer?.mobile || "N/A";
}

function getOfficerStatus(officer) {
  return officer?.accountStatus || officer?.accountStatusType || "UNKNOWN";
}

function OfficersLoadingState() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 5 }).map((_, i) => (
        <Skeleton key={i} className="h-16 w-full rounded-md" />
      ))}
    </div>
  );
}

export default function Officers() {
  const [officersData, setOfficersData] = useState(emptyOfficersPage);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [accountStatus, setAccountStatus] = useState("");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sortBy, setSortBy] = useState("createdAt");
  const [sortDir, setSortDir] = useState("desc");
  const [reloadKey, setReloadKey] = useState(0);
  const [selectedOfficer, setSelectedOfficer] = useState(null);

  const filter = useMemo(
    () => ({
      search: search.trim() || undefined,
      accountStatus: accountStatus || undefined,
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
      const data = await getAllOfficers(filter);
      setOfficersData(data || emptyOfficersPage);
    } catch (err) {
      setError(err?.message || "Failed to load officers");
      setOfficersData(emptyOfficersPage);
    } finally {
      setLoading(false);
    }
  }, [filter]);

  useEffect(() => {
    fetchOfficers();
  }, [page, size, sortBy, sortDir, reloadKey, fetchOfficers]);

  const resetFilters = () => {
    setSearch("");
    setAccountStatus("");
    setPage(0);
    setSize(10);
    setSortBy("createdAt");
    setSortDir("desc");
    setReloadKey((k) => k + 1);
  };

  const applyFilters = (e) => {
    if (e) e.preventDefault();
    setPage(0);
    setReloadKey((k) => k + 1);
  };

  const officers = officersData?.content ?? [];
  const pageInfo = officersData?.page || officersData;
  const totalPages = pageInfo?.totalPages ?? 0;
  const currentPage = pageInfo?.number ?? 0;
  const totalElements = pageInfo?.totalElements ?? officers.length;

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="Officers Roster"
        description="Inspect department officers across the system and review their current account statuses."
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
          icon={Users}
          title="Total Officers"
          value={totalElements}
          description="Matching officer accounts"
        />
        <StatCard
          icon={Building2}
          title="Current Page"
          value={`${currentPage + 1} / ${totalPages || 1}`}
          description="Active roster page"
        />
        <StatCard
          icon={BadgeAlert}
          title="Page Size"
          value={size}
          description="Rows displayed per page"
        />
      </div>

      <SectionPanel
        title="Filter Officers"
        description="Filter officers by keyword, account status, and sort order."
      >
        <form
          onSubmit={applyFilters}
          className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4"
        >
          <div className="space-y-1.5 sm:col-span-2">
            <label
              htmlFor="sa-officers-search"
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
                id="sa-officers-search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search name, email, mobile..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-officers-status"
              className="block text-sm font-medium text-foreground"
            >
              Account Status
            </label>
            <select
              id="sa-officers-status"
              value={accountStatus}
              onChange={(e) => setAccountStatus(e.target.value)}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="">All Statuses</option>
              <option value="ACTIVE">ACTIVE</option>
              <option value="PENDING">PENDING</option>
              <option value="INACTIVE">INACTIVE</option>
              <option value="BLOCKED">BLOCKED</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-officers-sortby"
              className="block text-sm font-medium text-foreground"
            >
              Sort By
            </label>
            <select
              id="sa-officers-sortby"
              value={sortBy}
              onChange={(e) => {
                setSortBy(e.target.value);
                setPage(0);
              }}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="createdAt">Created At</option>
              <option value="updatedAt">Updated At</option>
              <option value="firstName">First Name</option>
              <option value="lastName">Last Name</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-officers-sortdir"
              className="block text-sm font-medium text-foreground"
            >
              Direction
            </label>
            <select
              id="sa-officers-sortdir"
              value={sortDir}
              onChange={(e) => {
                setSortDir(e.target.value);
                setPage(0);
              }}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="desc">Descending</option>
              <option value="asc">Ascending</option>
            </select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-officers-size"
              className="block text-sm font-medium text-foreground"
            >
              Rows Per Page
            </label>
            <select
              id="sa-officers-size"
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

          <div className="flex flex-wrap items-end gap-2 sm:col-span-2 lg:col-span-2">
            <Button type="submit" size="sm">
              <Filter className="h-4 w-4" aria-hidden="true" />
              <span>Apply Filters</span>
            </Button>
            <Button type="button" variant="outline" size="sm" onClick={resetFilters}>
              <RotateCcw className="h-4 w-4" aria-hidden="true" />
              <span>Clear</span>
            </Button>
          </div>
        </form>
      </SectionPanel>

      <SectionPanel
        title="Officer Directory"
        description="Read-only roster returned by the Super Admin officers endpoint."
      >
        {loading ? (
          <OfficersLoadingState />
        ) : error ? (
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" aria-hidden="true" />
            <AlertTitle>Unable to load officers</AlertTitle>
            <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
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
            title="No officers found"
            description="No officers matched your current filters."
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
                    <TableHead>Officer</TableHead>
                    <TableHead>Department</TableHead>
                    <TableHead>Contact</TableHead>
                    <TableHead>Account Status</TableHead>
                    <TableHead className="text-right">Details</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {officers.map((officer) => {
                    const statusValue = getOfficerStatus(officer);
                    return (
                      <TableRow key={officer.id}>
                        <TableCell>
                          <p className="font-medium text-foreground">
                            {getOfficerName(officer)}
                          </p>
                          {officer.designation ? (
                            <p className="text-xs text-muted-foreground">
                              {officer.designation}
                            </p>
                          ) : null}
                          {officer.employeeId ? (
                            <p className="text-xs text-muted-foreground">
                              Employee ID: {officer.employeeId}
                            </p>
                          ) : null}
                        </TableCell>
                        <TableCell className="text-sm text-foreground">
                          {officer.departmentName || "N/A"}
                        </TableCell>
                        <TableCell className="text-xs text-muted-foreground">
                          <p className="text-foreground">
                            {getOfficerEmail(officer)}
                          </p>
                          <p className="mt-0.5">{getOfficerMobile(officer)}</p>
                        </TableCell>
                        <TableCell>
                          <Badge
                            variant={accountStatusVariants[statusValue] || "neutral"}
                          >
                            {statusValue}
                          </Badge>
                        </TableCell>
                        <TableCell className="text-right">
                          <Button
                            type="button"
                            variant="outline"
                            size="sm"
                            onClick={() => setSelectedOfficer(officer)}
                          >
                            <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                            <span>View Details</span>
                          </Button>
                        </TableCell>
                      </TableRow>
                    );
                  })}
                </TableBody>
              </Table>
            </div>

            <div className="grid gap-3 md:hidden">
              {officers.map((officer) => {
                const statusValue = getOfficerStatus(officer);
                return (
                  <div
                    key={officer.id}
                    className="rounded-md border border-border bg-background p-4"
                  >
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div>
                        <h3 className="font-semibold text-foreground">
                          {getOfficerName(officer)}
                        </h3>
                        <p className="mt-0.5 text-xs text-muted-foreground">
                          Department: {officer.departmentName || "N/A"}
                        </p>
                      </div>
                      <Badge variant={accountStatusVariants[statusValue] || "neutral"}>
                        {statusValue}
                      </Badge>
                    </div>
                    <p className="mt-2 text-xs text-muted-foreground">
                      Email: {getOfficerEmail(officer)} | Mobile:{" "}
                      {getOfficerMobile(officer)}
                    </p>
                    <div className="mt-3">
                      <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        className="w-full"
                        onClick={() => setSelectedOfficer(officer)}
                      >
                        View Officer Details
                      </Button>
                    </div>
                  </div>
                );
              })}
            </div>

            <div className="mt-5 flex flex-col gap-3 border-t border-border pt-4 sm:flex-row sm:items-center sm:justify-between">
              <p className="text-sm text-muted-foreground">
                Showing page <span className="font-medium text-foreground">{currentPage + 1}</span>{" "}
                of <span className="font-medium text-foreground">{totalPages || 1}</span>
              </p>

              <div className="flex gap-2">
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={page === 0 || loading}
                  onClick={() => setPage((p) => Math.max(p - 1, 0))}
                >
                  <ChevronLeft className="h-4 w-4" aria-hidden="true" />
                  <span>Previous</span>
                </Button>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={page + 1 >= totalPages || loading}
                  onClick={() => setPage((p) => p + 1)}
                >
                  <span>Next</span>
                  <ChevronRight className="h-4 w-4" aria-hidden="true" />
                </Button>
              </div>
            </div>
          </>
        )}
      </SectionPanel>

      <Dialog
        open={Boolean(selectedOfficer)}
        onOpenChange={(open) => !open && setSelectedOfficer(null)}
      >
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{getOfficerName(selectedOfficer)}</DialogTitle>
            <DialogDescription>
              Officer profile record returned by the Super Admin officers directory.
            </DialogDescription>
          </DialogHeader>

          {selectedOfficer ? (
            <dl className="grid gap-3 text-sm sm:grid-cols-2">
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Officer ID</dt>
                <dd className="mt-0.5 text-foreground">{selectedOfficer.id ?? "—"}</dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">
                  Employee ID
                </dt>
                <dd className="mt-0.5 text-foreground">
                  {selectedOfficer.employeeId || "—"}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Department</dt>
                <dd className="mt-0.5 text-foreground">
                  {selectedOfficer.departmentName || "—"}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Status</dt>
                <dd className="mt-0.5">
                  <Badge
                    variant={
                      accountStatusVariants[getOfficerStatus(selectedOfficer)] ||
                      "neutral"
                    }
                  >
                    {getOfficerStatus(selectedOfficer)}
                  </Badge>
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Email</dt>
                <dd className="mt-0.5 break-all text-foreground">
                  {getOfficerEmail(selectedOfficer)}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Mobile</dt>
                <dd className="mt-0.5 text-foreground">
                  {getOfficerMobile(selectedOfficer)}
                </dd>
              </div>
              {selectedOfficer.designation ? (
                <div>
                  <dt className="text-xs font-medium text-muted-foreground">
                    Designation
                  </dt>
                  <dd className="mt-0.5 text-foreground">
                    {selectedOfficer.designation}
                  </dd>
                </div>
              ) : null}
            </dl>
          ) : null}
        </DialogContent>
      </Dialog>
    </div>
  );
}
