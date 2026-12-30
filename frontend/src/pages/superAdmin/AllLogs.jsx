import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  ArrowUpDown,
  ChevronLeft,
  ChevronRight,
  Clock3,
  Eye,
  FileText,
  ListFilter,
  RefreshCw,
  Search,
  ShieldCheck,
  UserCircle2,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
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
import { EmptyState, PageHeading, SectionPanel } from "@/components/common";
import { formatDate } from "@/utils/formatDate";
import { getAllAuditLogs, getAuditSummary } from "@/services/auditService";

const actionBadgeVariant = (action) => {
  const v = (action || "").toUpperCase();
  if (["CREATE", "ASSIGN", "LOGIN"].includes(v)) return "success";
  if (["UPDATE", "REASSIGN", "TRANSFER"].includes(v)) return "info";
  if (["DELETE", "REJECT", "ESCALATE"].includes(v)) return "destructive";
  return "neutral";
};

const safeText = (value, fallback = "-") =>
  value === null || value === undefined || value === "" ? fallback : String(value);

const redactSensitiveText = (value, fallback = "-") => {
  if (value === null || value === undefined || value === "") return fallback;
  return String(value).replace(
    /("(?:password|token|accessToken|refreshToken|secret|otp|credential|privateKey|authorization)"\s*:\s*")([^"]*)(")/gi,
    "$1[REDACTED]$3"
  );
};

export default function AllLogs() {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [actionType, setActionType] = useState("all");
  const [entityName, setEntityName] = useState("all");
  const [actorId, setActorId] = useState("");
  const [entityId, setEntityId] = useState("");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sortBy, setSortBy] = useState("createdAt");
  const [direction, setDirection] = useState("DESC");

  const [selectedLog, setSelectedLog] = useState(null);
  const [summary, setSummary] = useState(null);

  const [pageMeta, setPageMeta] = useState({
    totalElements: 0,
    totalPages: 0,
    number: 0,
    size: 10,
  });

  const fetchLogs = useCallback(async () => {
    try {
      setError("");
      const data = await getAllAuditLogs({
        page,
        size,
        sortBy,
        direction,
        actorId: actorId || undefined,
        actionType: actionType !== "all" ? actionType : undefined,
        entityName: entityName !== "all" ? entityName : undefined,
        entityId: entityId || undefined,
      });

      const pageInfo = data?.page || data;
      setLogs(data?.content || []);
      setPageMeta({
        totalElements: pageInfo?.totalElements || 0,
        totalPages: pageInfo?.totalPages || 0,
        number: pageInfo?.number || 0,
        size: pageInfo?.size || size,
      });
    } catch (e) {
      setError(e?.message || "Failed to load audit logs");
      setLogs([]);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [page, size, sortBy, direction, actorId, actionType, entityName, entityId]);

  const fetchSummary = useCallback(async () => {
    try {
      const data = await getAuditSummary();
      setSummary(data);
    } catch {
      setSummary(null);
    }
  }, []);

  useEffect(() => {
    fetchLogs();
    fetchSummary();
  }, [fetchLogs, fetchSummary]);

  const filteredLogs = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return logs;
    return logs.filter((log) =>
      [
        log.actor?.name,
        log.actorName,
        log.actorEmail,
        log.actionType,
        log.entityName,
        log.entityId,
        log.remarks,
        log.oldValue,
        log.newValue,
      ]
        .filter(Boolean)
        .some((value) => String(value).toLowerCase().includes(q))
    );
  }, [logs, search]);

  const handleRefresh = async () => {
    setRefreshing(true);
    await Promise.all([fetchLogs(), fetchSummary()]);
  };

  const clearFilters = () => {
    setSearch("");
    setActionType("all");
    setEntityName("all");
    setActorId("");
    setEntityId("");
    setPage(0);
    setSize(10);
    setSortBy("createdAt");
    setDirection("DESC");
  };

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="Audit Logs"
        description="Inspect recorded administrative actions, entity state transitions, and system audit events."
        actions={
          <>
            <Button type="button" variant="outline" size="sm" onClick={clearFilters}>
              <ListFilter className="h-4 w-4" aria-hidden="true" />
              <span>Reset Filters</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={handleRefresh}
              disabled={refreshing}
            >
              <RefreshCw
                className={`h-4 w-4 ${refreshing ? "animate-spin" : ""}`}
                aria-hidden="true"
              />
              <span>Refresh</span>
            </Button>
          </>
        }
      />

      {summary ? (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Total Logs"
              value={summary.totalLogs ?? 0}
              description="Audit events recorded"
              icon={FileText}
            />
            <StatCard
              title="Last Log Time"
              value={summary.lastLogAt ? formatDate(summary.lastLogAt) : "-"}
              description="Most recent activity timestamp"
              icon={Clock3}
            />
            <StatCard
              title="Top Action"
              value={summary.logsByAction?.[0]?.name || "-"}
              description="Most frequent action type"
              icon={UserCircle2}
            />
            <StatCard
              title="Top Entity"
              value={summary.logsByEntity?.[0]?.name || "-"}
              description="Most frequently changed entity"
              icon={ShieldCheck}
            />
          </div>

          <div className="grid gap-6 xl:grid-cols-3">
            <SectionPanel
              title="By Action"
              description="Frequency by event action type"
            >
              {summary.logsByAction?.length ? (
                <div className="space-y-2">
                  {summary.logsByAction.map((item) => (
                    <div
                      key={item.name}
                      className="flex items-center justify-between rounded-md border border-border bg-background px-3 py-2 text-sm"
                    >
                      <span className="font-medium text-foreground">{item.name}</span>
                      <Badge variant="neutral">{item.count}</Badge>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">No action summary data.</p>
              )}
            </SectionPanel>

            <SectionPanel
              title="By Entity"
              description="Entities modified across audit events"
            >
              {summary.logsByEntity?.length ? (
                <div className="space-y-2">
                  {summary.logsByEntity.map((item) => (
                    <div
                      key={item.name}
                      className="flex items-center justify-between rounded-md border border-border bg-background px-3 py-2 text-sm"
                    >
                      <span className="font-medium text-foreground">{item.name}</span>
                      <Badge variant="neutral">{item.count}</Badge>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">No entity summary data.</p>
              )}
            </SectionPanel>

            <SectionPanel
              title="By Actor"
              description="Accounts generating audit entries"
            >
              {summary.logsByActor?.length ? (
                <div className="space-y-2">
                  {summary.logsByActor.map((item) => (
                    <div
                      key={item.name}
                      className="flex items-center justify-between rounded-md border border-border bg-background px-3 py-2 text-sm"
                    >
                      <span className="truncate font-medium text-foreground">
                        {item.name}
                      </span>
                      <Badge variant="neutral">{item.count}</Badge>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground">No actor summary data.</p>
              )}
            </SectionPanel>
          </div>
        </>
      ) : null}

      <SectionPanel
        title="Log Filters"
        description="Search the current page of logs or filter by action type, entity, actor ID, or entity ID."
      >
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div className="space-y-1.5 sm:col-span-2">
            <label
              htmlFor="sa-logs-search"
              className="block text-sm font-medium text-foreground"
            >
              Search Current Page
            </label>
            <div className="relative">
              <Search
                className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
                aria-hidden="true"
              />
              <Input
                id="sa-logs-search"
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
                placeholder="Search actor, action, entity, remarks..."
                className="pl-9"
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-logs-actorid"
              className="block text-sm font-medium text-foreground"
            >
              Actor ID
            </label>
            <Input
              id="sa-logs-actorid"
              value={actorId}
              onChange={(e) => {
                setActorId(e.target.value);
                setPage(0);
              }}
              placeholder="Numeric actor ID"
            />
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-logs-entityid"
              className="block text-sm font-medium text-foreground"
            >
              Entity ID
            </label>
            <Input
              id="sa-logs-entityid"
              value={entityId}
              onChange={(e) => {
                setEntityId(e.target.value);
                setPage(0);
              }}
              placeholder="Numeric entity ID"
            />
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-logs-action"
              className="block text-sm font-medium text-foreground"
            >
              Action Type
            </label>
            <Select
              value={actionType}
              onValueChange={(value) => {
                setActionType(value);
                setPage(0);
              }}
            >
              <SelectTrigger id="sa-logs-action">
                <SelectValue placeholder="All actions" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All actions</SelectItem>
                <SelectItem value="CREATE">CREATE</SelectItem>
                <SelectItem value="UPDATE">UPDATE</SelectItem>
                <SelectItem value="DELETE">DELETE</SelectItem>
                <SelectItem value="ASSIGN">ASSIGN</SelectItem>
                <SelectItem value="ESCALATE">ESCALATE</SelectItem>
                <SelectItem value="LOGIN">LOGIN</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-logs-entity"
              className="block text-sm font-medium text-foreground"
            >
              Entity
            </label>
            <Select
              value={entityName}
              onValueChange={(value) => {
                setEntityName(value);
                setPage(0);
              }}
            >
              <SelectTrigger id="sa-logs-entity">
                <SelectValue placeholder="All entities" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All entities</SelectItem>
                <SelectItem value="Complaint">Complaint</SelectItem>
                <SelectItem value="User">User</SelectItem>
                <SelectItem value="Department">Department</SelectItem>
                <SelectItem value="Assignment">Assignment</SelectItem>
                <SelectItem value="Feedback">Feedback</SelectItem>
                <SelectItem value="Escalation">Escalation</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1.5">
            <label
              htmlFor="sa-logs-size"
              className="block text-sm font-medium text-foreground"
            >
              Rows Per Page
            </label>
            <Select
              value={String(size)}
              onValueChange={(value) => {
                setSize(Number(value));
                setPage(0);
              }}
            >
              <SelectTrigger id="sa-logs-size">
                <SelectValue placeholder="Rows" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="10">10 rows</SelectItem>
                <SelectItem value="20">20 rows</SelectItem>
                <SelectItem value="50">50 rows</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="flex items-end">
            <Button
              type="button"
              variant="outline"
              className="w-full"
              onClick={() => setDirection((d) => (d === "DESC" ? "ASC" : "DESC"))}
            >
              <ArrowUpDown className="h-4 w-4" aria-hidden="true" />
              <span>Order: {direction}</span>
            </Button>
          </div>
        </div>
      </SectionPanel>

      <SectionPanel
        title="Audit Events"
        description={`Showing ${filteredLogs.length} record${filteredLogs.length === 1 ? "" : "s"}${
          pageMeta.totalElements ? ` out of ${pageMeta.totalElements} total` : ""
        }.`}
      >
        {loading ? (
          <div className="space-y-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <Skeleton key={i} className="h-14 w-full rounded-md" />
            ))}
          </div>
        ) : error ? (
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" aria-hidden="true" />
            <AlertTitle>Unable to load audit logs</AlertTitle>
            <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <span>{error}</span>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={fetchLogs}
              >
                Retry
              </Button>
            </AlertDescription>
          </Alert>
        ) : filteredLogs.length === 0 ? (
          <EmptyState
            title="No audit logs found"
            description="No audit entries matched your current filters."
            action={
              <Button type="button" variant="outline" size="sm" onClick={clearFilters}>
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
                    <TableHead>Time</TableHead>
                    <TableHead>Actor</TableHead>
                    <TableHead>Action</TableHead>
                    <TableHead>Entity</TableHead>
                    <TableHead>Entity ID</TableHead>
                    <TableHead>Remarks</TableHead>
                    <TableHead className="text-right">Details</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {filteredLogs.map((log) => (
                    <TableRow key={log.id}>
                      <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                        {formatDate(log.createdAt)}
                      </TableCell>
                      <TableCell>
                        <p className="font-medium text-foreground">
                          {safeText(log.actor?.name || log.actorName)}
                        </p>
                        {log.actorEmail ? (
                          <p className="text-xs text-muted-foreground">
                            {log.actorEmail}
                          </p>
                        ) : log.actor?.id ? (
                          <p className="text-xs text-muted-foreground">
                            Actor ID: {log.actor.id}
                          </p>
                        ) : null}
                      </TableCell>
                      <TableCell>
                        <Badge variant={actionBadgeVariant(log.actionType)}>
                          {safeText(log.actionType)}
                        </Badge>
                      </TableCell>
                      <TableCell className="text-sm text-foreground">
                        {safeText(log.entityName)}
                      </TableCell>
                      <TableCell className="font-mono text-xs text-muted-foreground">
                        {safeText(log.entityId)}
                      </TableCell>
                      <TableCell className="max-w-[280px] truncate text-sm text-muted-foreground">
                        {redactSensitiveText(log.remarks)}
                      </TableCell>
                      <TableCell className="text-right">
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={() => setSelectedLog(log)}
                        >
                          <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                          <span>View</span>
                        </Button>
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            </div>

            <div className="grid gap-3 md:hidden">
              {filteredLogs.map((log) => (
                <div
                  key={log.id}
                  className="rounded-md border border-border bg-background p-4"
                >
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <Badge variant={actionBadgeVariant(log.actionType)}>
                      {safeText(log.actionType)}
                    </Badge>
                    <span className="text-xs text-muted-foreground">
                      {formatDate(log.createdAt)}
                    </span>
                  </div>
                  <p className="mt-2 font-medium text-foreground">
                    {safeText(log.entityName)} #{safeText(log.entityId)}
                  </p>
                  <p className="mt-0.5 text-xs text-muted-foreground">
                    Actor: {safeText(log.actor?.name || log.actorName)}
                    {log.actorEmail ? ` (${log.actorEmail})` : ""}
                  </p>
                  {log.remarks ? (
                    <p className="mt-2 line-clamp-2 text-xs text-muted-foreground">
                      {redactSensitiveText(log.remarks)}
                    </p>
                  ) : null}
                  <div className="mt-3">
                    <Button
                      type="button"
                      variant="outline"
                      size="sm"
                      className="w-full"
                      onClick={() => setSelectedLog(log)}
                    >
                      Inspect Event
                    </Button>
                  </div>
                </div>
              ))}
            </div>
          </>
        )}

        <div className="mt-5 flex flex-col gap-3 border-t border-border pt-4 sm:flex-row sm:items-center sm:justify-between">
          <p className="text-sm text-muted-foreground">
            Page <span className="font-medium text-foreground">{pageMeta.number + 1}</span>{" "}
            of <span className="font-medium text-foreground">{pageMeta.totalPages || 1}</span>
          </p>
          <div className="flex items-center gap-2">
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={page <= 0 || loading}
              onClick={() => setPage((p) => Math.max(0, p - 1))}
            >
              <ChevronLeft className="h-4 w-4" aria-hidden="true" />
              <span>Previous</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={
                pageMeta.totalPages === 0 || page >= pageMeta.totalPages - 1 || loading
              }
              onClick={() => setPage((p) => p + 1)}
            >
              <span>Next</span>
              <ChevronRight className="h-4 w-4" aria-hidden="true" />
            </Button>
          </div>
        </div>
      </SectionPanel>

      <Dialog
        open={Boolean(selectedLog)}
        onOpenChange={(open) => !open && setSelectedLog(null)}
      >
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>Audit Log Details</DialogTitle>
            <DialogDescription>
              Recorded audit metadata with sensitive tokens redacted if present.
            </DialogDescription>
          </DialogHeader>

          {selectedLog ? (
            <div className="space-y-4">
              <dl className="grid gap-3 text-sm sm:grid-cols-2">
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <dt className="text-xs font-medium text-muted-foreground">Actor</dt>
                  <dd className="mt-1 font-medium text-foreground">
                    {safeText(selectedLog.actor?.name || selectedLog.actorName)}
                  </dd>
                  <dd className="text-xs text-muted-foreground">
                    {selectedLog.actorEmail ||
                      (selectedLog.actor?.id
                        ? `Actor ID: ${selectedLog.actor.id}`
                        : "-")}
                  </dd>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <dt className="text-xs font-medium text-muted-foreground">
                    Timestamp
                  </dt>
                  <dd className="mt-1 font-medium text-foreground">
                    {formatDate(selectedLog.createdAt)}
                  </dd>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <dt className="text-xs font-medium text-muted-foreground">Action</dt>
                  <dd className="mt-1">
                    <Badge variant={actionBadgeVariant(selectedLog.actionType)}>
                      {safeText(selectedLog.actionType)}
                    </Badge>
                  </dd>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <dt className="text-xs font-medium text-muted-foreground">Entity</dt>
                  <dd className="mt-1 font-medium text-foreground">
                    {safeText(selectedLog.entityName)} #{safeText(selectedLog.entityId)}
                  </dd>
                </div>
              </dl>

              <div className="grid gap-3 md:grid-cols-2">
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <p className="text-xs font-medium text-muted-foreground">
                    Previous Value
                  </p>
                  <pre className="mt-2 max-h-48 overflow-auto whitespace-pre-wrap break-words font-mono text-xs text-foreground">
                    {redactSensitiveText(selectedLog.oldValue)}
                  </pre>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <p className="text-xs font-medium text-muted-foreground">New Value</p>
                  <pre className="mt-2 max-h-48 overflow-auto whitespace-pre-wrap break-words font-mono text-xs text-foreground">
                    {redactSensitiveText(selectedLog.newValue)}
                  </pre>
                </div>
              </div>

              <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                <p className="text-xs font-medium text-muted-foreground">Remarks</p>
                <p className="mt-1 text-sm text-foreground">
                  {redactSensitiveText(selectedLog.remarks)}
                </p>
              </div>
            </div>
          ) : null}
        </DialogContent>
      </Dialog>
    </div>
  );
}
