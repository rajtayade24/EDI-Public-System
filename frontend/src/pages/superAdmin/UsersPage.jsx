import React, { useCallback, useEffect, useState } from "react";
import {
  AlertCircle,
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
import { getUsers } from "@/services/userService";
import { formatDate } from "@/utils/formatDate";

const statusBadgeVariant = {
  ACTIVE: "success",
  PENDING: "warning",
  INACTIVE: "neutral",
  BLOCKED: "destructive",
};

function getFullName(user) {
  return (
    [user?.firstName, user?.middleName, user?.lastName]
      .filter(Boolean)
      .join(" ") || "Unnamed user"
  );
}

function getDepartmentName(user) {
  if (!user?.department) return "—";
  if (typeof user.department === "object") {
    return user.department.name || user.department.departmentName || "—";
  }
  return String(user.department);
}

function UsersLoadingState() {
  return (
    <div className="space-y-3">
      {Array.from({ length: 6 }).map((_, i) => (
        <Skeleton key={i} className="h-16 w-full rounded-md" />
      ))}
    </div>
  );
}

export default function UsersPage() {
  const [users, setUsers] = useState([]);
  const [pageData, setPageData] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [active, setActive] = useState("");
  const [page, setPage] = useState(0);
  const [reloadKey, setReloadKey] = useState(0);
  const [selectedUser, setSelectedUser] = useState(null);

  const fetchUsers = useCallback(async () => {
    try {
      setLoading(true);
      setError("");

      const data = await getUsers({
        search: search.trim() || undefined,
        active: active === "" ? undefined : active === "true",
        page,
      });

      setUsers(data?.content || []);
      setPageData(data || {});
    } catch (err) {
      setError(err?.message || "Failed to load users.");
      setUsers([]);
    } finally {
      setLoading(false);
    }
  }, [search, active, page]);

  useEffect(() => {
    fetchUsers();
  }, [page, reloadKey, fetchUsers]);

  const handleApply = (e) => {
    if (e) e.preventDefault();
    setPage(0);
    setReloadKey((k) => k + 1);
  };

  const handleReset = () => {
    setSearch("");
    setActive("");
    setPage(0);
    setReloadKey((k) => k + 1);
  };

  const pageInfo = pageData?.page || pageData;
  const totalPages = pageInfo?.totalPages ?? 0;
  const currentPage = pageInfo?.number ?? 0;
  const totalElements = pageInfo?.totalElements ?? users.length;

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="User Directory"
        description="Inspect registered citizen, officer, and administrator accounts and verify their active status."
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
          title="Total Accounts"
          value={totalElements}
          description="Accounts matching active filter"
        />
        <StatCard
          icon={Filter}
          title="Active Status Filter"
          value={active === "" ? "All" : active === "true" ? "Active" : "Inactive"}
          description="Current account state filter"
        />
        <StatCard
          icon={Users}
          title="Current Page"
          value={`${currentPage + 1} / ${totalPages || 1}`}
          description="Paginated directory view"
        />
      </div>

      <SectionPanel
        title="Filter Users"
        description="Search by name, email, or mobile number and filter by active/inactive account status."
      >
        <form onSubmit={handleApply} className="grid gap-4 sm:grid-cols-3">
          <div className="space-y-1.5 sm:col-span-2">
            <label
              htmlFor="sa-users-search"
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
                id="sa-users-search"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search name, email, mobile..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-users-active"
              className="block text-sm font-medium text-foreground"
            >
              Account State
            </label>
            <select
              id="sa-users-active"
              value={active}
              onChange={(e) => setActive(e.target.value)}
              className="h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm text-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring"
            >
              <option value="">All States</option>
              <option value="true">Active</option>
              <option value="false">Inactive</option>
            </select>
          </div>

          <div className="flex flex-wrap gap-2 sm:col-span-3">
            <Button type="submit" size="sm">
              <Filter className="h-4 w-4" aria-hidden="true" />
              <span>Apply Filters</span>
            </Button>
            <Button type="button" variant="outline" size="sm" onClick={handleReset}>
              <RotateCcw className="h-4 w-4" aria-hidden="true" />
              <span>Reset</span>
            </Button>
          </div>
        </form>
      </SectionPanel>

      <SectionPanel
        title="Registered Users"
        description="Read-only account roster returned by the Super Admin user endpoint."
      >
        {loading ? (
          <UsersLoadingState />
        ) : error ? (
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" aria-hidden="true" />
            <AlertTitle>Unable to load users</AlertTitle>
            <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <span>{error}</span>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={fetchUsers}
              >
                Retry
              </Button>
            </AlertDescription>
          </Alert>
        ) : users.length === 0 ? (
          <EmptyState
            title="No users found"
            description="No user records matched your search or active-state filter."
            action={
              <Button type="button" variant="outline" size="sm" onClick={handleReset}>
                Clear Filters
              </Button>
            }
          />
        ) : (
          <>
            <div className="hidden overflow-x-auto md:block">
              <Table>
                <TableHeader>
                  <TableRow>
                    <TableHead>Name</TableHead>
                    <TableHead>Contact</TableHead>
                    <TableHead>Role</TableHead>
                    <TableHead>Department</TableHead>
                    <TableHead>Account Status</TableHead>
                    <TableHead className="text-right">Details</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {users.map((user) => {
                    const statusValue = user.accountStatusType || "UNKNOWN";
                    return (
                      <TableRow key={user.id}>
                        <TableCell className="font-medium text-foreground">
                          {getFullName(user)}
                        </TableCell>
                        <TableCell className="text-xs text-muted-foreground">
                          <p className="text-foreground">{user.email || "—"}</p>
                          <p className="mt-0.5">{user.mobile || "—"}</p>
                        </TableCell>
                        <TableCell>
                          <Badge variant="neutral">{user.role || "—"}</Badge>
                        </TableCell>
                        <TableCell className="text-sm text-muted-foreground">
                          {getDepartmentName(user)}
                        </TableCell>
                        <TableCell>
                          <Badge
                            variant={statusBadgeVariant[statusValue] || "neutral"}
                          >
                            {statusValue}
                          </Badge>
                        </TableCell>
                        <TableCell className="text-right">
                          <Button
                            type="button"
                            variant="outline"
                            size="sm"
                            onClick={() => setSelectedUser(user)}
                          >
                            <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                            <span>View</span>
                          </Button>
                        </TableCell>
                      </TableRow>
                    );
                  })}
                </TableBody>
              </Table>
            </div>

            <div className="grid gap-3 md:hidden">
              {users.map((user) => {
                const statusValue = user.accountStatusType || "UNKNOWN";
                return (
                  <div
                    key={user.id}
                    className="rounded-md border border-border bg-background p-4"
                  >
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div>
                        <h3 className="font-semibold text-foreground">
                          {getFullName(user)}
                        </h3>
                        <p className="mt-0.5 text-xs text-muted-foreground">
                          {user.email || "—"}
                        </p>
                      </div>
                      <Badge variant={statusBadgeVariant[statusValue] || "neutral"}>
                        {statusValue}
                      </Badge>
                    </div>
                    <div className="mt-2.5 flex flex-wrap gap-2 text-xs text-muted-foreground">
                      <Badge variant="neutral">{user.role || "—"}</Badge>
                      <span>Mobile: {user.mobile || "—"}</span>
                      {user.department ? (
                        <span>Department: {getDepartmentName(user)}</span>
                      ) : null}
                    </div>
                    <div className="mt-3">
                      <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        className="w-full"
                        onClick={() => setSelectedUser(user)}
                      >
                        View Account Details
                      </Button>
                    </div>
                  </div>
                );
              })}
            </div>

            <div className="mt-5 flex flex-col gap-3 border-t border-border pt-4 sm:flex-row sm:items-center sm:justify-between">
              <p className="text-sm text-muted-foreground">
                Page <span className="font-medium text-foreground">{currentPage + 1}</span>{" "}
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
                  disabled={totalPages === 0 || page + 1 >= totalPages || loading}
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
        open={Boolean(selectedUser)}
        onOpenChange={(open) => !open && setSelectedUser(null)}
      >
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{getFullName(selectedUser)}</DialogTitle>
            <DialogDescription>
              Account details retrieved from the Super Admin user directory.
            </DialogDescription>
          </DialogHeader>

          {selectedUser ? (
            <dl className="grid gap-3 text-sm sm:grid-cols-2">
              <div>
                <dt className="text-xs font-medium text-muted-foreground">User ID</dt>
                <dd className="mt-0.5 text-foreground">{selectedUser.id ?? "—"}</dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Role</dt>
                <dd className="mt-0.5 text-foreground">{selectedUser.role || "—"}</dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Email</dt>
                <dd className="mt-0.5 break-all text-foreground">
                  {selectedUser.email || "—"}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Mobile</dt>
                <dd className="mt-0.5 text-foreground">{selectedUser.mobile || "—"}</dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">
                  Account Status
                </dt>
                <dd className="mt-0.5">
                  <Badge
                    variant={
                      statusBadgeVariant[selectedUser.accountStatusType] || "neutral"
                    }
                  >
                    {selectedUser.accountStatusType || "UNKNOWN"}
                  </Badge>
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Department</dt>
                <dd className="mt-0.5 text-foreground">
                  {getDepartmentName(selectedUser)}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Created</dt>
                <dd className="mt-0.5 text-foreground">
                  {selectedUser.createdAt ? formatDate(selectedUser.createdAt) : "—"}
                </dd>
              </div>
              <div>
                <dt className="text-xs font-medium text-muted-foreground">Updated</dt>
                <dd className="mt-0.5 text-foreground">
                  {selectedUser.updatedAt ? formatDate(selectedUser.updatedAt) : "—"}
                </dd>
              </div>
            </dl>
          ) : null}
        </DialogContent>
      </Dialog>
    </div>
  );
}
