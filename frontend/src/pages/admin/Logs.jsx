import React, { useEffect, useMemo, useState } from "react";
import {
  Search,
  RefreshCw,
  Eye,
  ChevronLeft,
  ChevronRight,
  ShieldCheck,
  Clock3,
  FileText,
  Filter,
} from "lucide-react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription } from "@/components/ui/dialog";
import { ScrollArea } from "@/components/ui/scroll-area";
import { Skeleton } from "@/components/ui/skeleton";
import { formatDate } from "@/utils/formatDate";
import { getDepartmentAuditLogs, getDepartmentAuditSummary } from "@/services/auditService";

const safeText = (value, fallback = "-") =>
  value === null || value === undefined || value === "" ? fallback : String(value);

const actionBadgeClass = (action) => {
  const v = (action || "").toUpperCase();
  if (["CREATE", "ASSIGN"].includes(v))
    return "border-emerald-500/30 bg-emerald-500/10 text-emerald-700 dark:text-emerald-300";
  if (["UPDATE", "TRANSFER"].includes(v))
    return "border-blue-500/30 bg-blue-500/10 text-blue-700 dark:text-blue-300";
  if (["REJECT", "ESCALATE", "DELETE"].includes(v))
    return "border-rose-500/30 bg-rose-500/10 text-rose-700 dark:text-rose-300";
  return "border-slate-500/30 bg-slate-500/10 text-slate-700 dark:text-slate-300";
};

const StatCard = ({ title, value, description, icon: Icon }) => (
  <Card className="rounded-3xl border-border bg-card text-card-foreground shadow-sm transition-all hover:-translate-y-0.5 hover:shadow-md">
    <CardContent className="p-5">
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="text-sm text-muted-foreground">{title}</p>
          <div className="mt-2 text-2xl font-semibold tracking-tight text-foreground">{value}</div>
          <p className="mt-1 text-xs text-muted-foreground">{description}</p>
        </div>
        <div className="rounded-2xl border border-border bg-muted/20 p-3 text-primary">
          <Icon className="h-5 w-5" />
        </div>
      </div>
    </CardContent>
  </Card>
);

const Logs = () => {
  const [logs, setLogs] = useState([]);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const [search, setSearch] = useState("");
  const [actionType, setActionType] = useState("all");
  const [entityName, setEntityName] = useState("all");
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(10);
  const [sortBy, setSortBy] = useState("createdAt");
  const [direction, setDirection] = useState("DESC");
  const [selectedLog, setSelectedLog] = useState(null);
  const [pageMeta, setPageMeta] = useState({
    totalElements: 0,
    totalPages: 0,
    number: 0,
    size: 10,
  });

  const fetchLogs = async () => {
    const data = await getDepartmentAuditLogs({
      page,
      size,
      sortBy,
      direction,
      actionType: actionType !== "all" ? actionType : undefined,
      entityName: entityName !== "all" ? entityName : undefined,
    });
    return data;
  };

  const fetchSummary = async () => {
    const data = await getDepartmentAuditSummary();
    return data;
  };

  const loadData = async (showRefresh = false) => {
    try {
      setError("");
      if (showRefresh) setRefreshing(true);
      else setLoading(true);

      const [logsData, summaryData] = await Promise.all([fetchLogs(), fetchSummary()]);

      setLogs(logsData.content || []);
      setSummary(summaryData || null);
      setPageMeta({
        totalElements: logsData.totalElements || 0,
        totalPages: logsData.totalPages || 0,
        number: logsData.number || 0,
        size: logsData.size || size,
      });
    } catch (e) {
      setError(e?.message || "Failed to load audit logs");
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  useEffect(() => {
    loadData(false);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page, size, sortBy, direction, actionType, entityName]);

  const filteredLogs = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return logs;
    return logs.filter((log) => {
      return [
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
        .some((value) => String(value).toLowerCase().includes(q));
    });
  }, [logs, search]);

  const clearFilters = () => {
    setSearch("");
    setActionType("all");
    setEntityName("all");
    setPage(0);
    setSize(10);
    setSortBy("createdAt");
    setDirection("DESC");
  };

  const refresh = async () => loadData(true);

  return (
    <div className="space-y-6 p-4 text-foreground md:p-6 lg:p-8">
      <div className="flex flex-col gap-3 md:flex-row md:items-end md:justify-between">
        <div>
          <div className="flex items-center gap-2 text-sm text-muted-foreground">
            <ShieldCheck className="h-4 w-4" />
            Department Admin
          </div>
          <h1 className="text-2xl font-semibold tracking-tight text-foreground md:text-3xl">
            Department Logs
          </h1>
          <p className="mt-1 text-sm text-muted-foreground">
            View only the activity related to your department.
          </p>
        </div>

        <div className="flex flex-wrap gap-2">
          <Button
            variant="outline"
            onClick={clearFilters}
            className="rounded-2xl border-border bg-card/80 shadow-sm transition hover:-translate-y-0.5 hover:bg-muted/40 hover:shadow-md"
          >
            <Filter className="mr-2 h-4 w-4" />
            Reset
          </Button>
          <Button className="rounded-2xl shadow-sm transition hover:-translate-y-0.5 hover:shadow-md" onClick={refresh} disabled={refreshing}>
            <RefreshCw className={`mr-2 h-4 w-4 ${refreshing ? "animate-spin" : ""}`} />
            Refresh
          </Button>
        </div>
      </div>

      {summary && (
        <div className="grid gap-4 md:grid-cols-3">
          <StatCard
            title="Total Logs"
            value={summary.totalLogs ?? 0}
            description="Department activity events"
            icon={FileText}
          />
          <StatCard
            title="Last Activity"
            value={summary.lastLogAt ? formatDate(summary.lastLogAt) : "-"}
            description="Most recent department event"
            icon={Clock3}
          />
          <StatCard
            title="Top Action"
            value={summary.logsByAction?.[0]?.name || "-"}
            description="Most frequent action type"
            icon={ShieldCheck}
          />
        </div>
      )}

      {summary && (
        <div className="grid gap-4 xl:grid-cols-2">
          <Card className="rounded-3xl border-border bg-card text-card-foreground shadow-sm">
            <CardHeader className="border-b border-border/60 pb-3">
              <CardTitle className="text-base text-foreground">Actions</CardTitle>
              <CardDescription className="text-muted-foreground">What happens most in your department</CardDescription>
            </CardHeader>
            <CardContent className="space-y-2 p-6">
              {(summary.logsByAction || []).map((item) => (
                <div key={item.name} className="flex items-center justify-between rounded-2xl border border-border bg-muted/20 px-3 py-2">
                  <span className="text-sm font-medium text-foreground">{item.name}</span>
                  <Badge variant="secondary" className="rounded-full">
                    {item.count}
                  </Badge>
                </div>
              ))}
              {!summary.logsByAction?.length && <p className="text-sm text-muted-foreground">No data</p>}
            </CardContent>
          </Card>

          <Card className="rounded-3xl border-border bg-card text-card-foreground shadow-sm">
            <CardHeader className="border-b border-border/60 pb-3">
              <CardTitle className="text-base text-foreground">Entities</CardTitle>
              <CardDescription className="text-muted-foreground">Most updated entities in this department</CardDescription>
            </CardHeader>
            <CardContent className="space-y-2 p-6">
              {(summary.logsByEntity || []).map((item) => (
                <div key={item.name} className="flex items-center justify-between rounded-2xl border border-border bg-muted/20 px-3 py-2">
                  <span className="text-sm font-medium text-foreground">{item.name}</span>
                  <Badge variant="secondary" className="rounded-full">
                    {item.count}
                  </Badge>
                </div>
              ))}
              {!summary.logsByEntity?.length && <p className="text-sm text-muted-foreground">No data</p>}
            </CardContent>
          </Card>
        </div>
      )}

      <Card className="rounded-3xl border-border bg-card text-card-foreground shadow-sm">
        <CardHeader>
          <CardTitle className="text-base text-foreground">Filters</CardTitle>
          <CardDescription className="text-muted-foreground">Search and narrow down the log list</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-5">
            <div className="relative xl:col-span-2">
              <Search className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                placeholder="Search by actor, action, entity, remarks..."
                className="h-11 rounded-2xl border-border bg-background pl-9 text-foreground placeholder:text-muted-foreground"
              />
            </div>

            <Select
              value={actionType}
              onValueChange={(value) => {
                setActionType(value);
                setPage(0);
              }}
            >
              <SelectTrigger className="h-11 rounded-2xl border-border bg-background text-foreground">
                <SelectValue placeholder="Action type" />
              </SelectTrigger>
              <SelectContent className="rounded-2xl border-border bg-card text-foreground">
                <SelectItem value="all">All actions</SelectItem>
                <SelectItem value="CREATE">CREATE</SelectItem>
                <SelectItem value="UPDATE">UPDATE</SelectItem>
                <SelectItem value="ASSIGN">ASSIGN</SelectItem>
                <SelectItem value="ESCALATE">ESCALATE</SelectItem>
                <SelectItem value="LOGIN">LOGIN</SelectItem>
              </SelectContent>
            </Select>

            <Select
              value={entityName}
              onValueChange={(value) => {
                setEntityName(value);
                setPage(0);
              }}
            >
              <SelectTrigger className="h-11 rounded-2xl border-border bg-background text-foreground">
                <SelectValue placeholder="Entity" />
              </SelectTrigger>
              <SelectContent className="rounded-2xl border-border bg-card text-foreground">
                <SelectItem value="all">All entities</SelectItem>
                <SelectItem value="Complaint">Complaint</SelectItem>
                <SelectItem value="User">User</SelectItem>
                <SelectItem value="Department">Department</SelectItem>
                <SelectItem value="Feedback">Feedback</SelectItem>
                <SelectItem value="Escalation">Escalation</SelectItem>
              </SelectContent>
            </Select>

            <Select
              value={String(size)}
              onValueChange={(value) => {
                setSize(Number(value));
                setPage(0);
              }}
            >
              <SelectTrigger className="h-11 rounded-2xl border-border bg-background text-foreground">
                <SelectValue placeholder="Rows" />
              </SelectTrigger>
              <SelectContent className="rounded-2xl border-border bg-card text-foreground">
                <SelectItem value="10">10 rows</SelectItem>
                <SelectItem value="20">20 rows</SelectItem>
                <SelectItem value="50">50 rows</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </CardContent>
      </Card>

      <Card className="rounded-3xl border-border bg-card text-card-foreground shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between gap-3 border-b border-border/60">
          <div>
            <CardTitle className="text-base text-foreground">Audit Logs</CardTitle>
            <CardDescription className="text-muted-foreground">
              Showing {filteredLogs.length} logs on this page · Total {pageMeta.totalElements}
            </CardDescription>
          </div>
          <Button
            variant="outline"
            size="sm"
            className="rounded-2xl border-border bg-card/80"
            onClick={() => setDirection((d) => (d === "DESC" ? "ASC" : "DESC"))}
          >
            {direction}
          </Button>
        </CardHeader>

        <CardContent className="p-6">
          {loading ? (
            <div className="space-y-3">
              {Array.from({ length: 5 }).map((_, i) => (
                <Skeleton key={i} className="h-14 w-full rounded-2xl" />
              ))}
            </div>
          ) : error ? (
            <div className="rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700 shadow-sm dark:border-rose-500/30 dark:bg-rose-500/10 dark:text-rose-300">
              {error}
            </div>
          ) : filteredLogs.length === 0 ? (
            <div className="rounded-2xl border border-dashed border-border p-8 text-center text-sm text-muted-foreground">
              No logs found.
            </div>
          ) : (
            <div className="overflow-hidden rounded-2xl border border-border">
              <ScrollArea className="w-full">
                <table className="w-full min-w-[1000px] text-left text-sm">
                  <thead className="border-b border-border bg-muted/40 text-muted-foreground">
                    <tr>
                      <th className="px-4 py-3 font-medium">Time</th>
                      <th className="px-4 py-3 font-medium">Actor</th>
                      <th className="px-4 py-3 font-medium">Action</th>
                      <th className="px-4 py-3 font-medium">Entity</th>
                      <th className="px-4 py-3 font-medium">Remarks</th>
                      <th className="px-4 py-3 font-medium">Details</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredLogs.map((log) => (
                      <tr
                        key={log.id}
                        className="border-b border-border last:border-b-0 transition hover:bg-muted/30"
                      >
                        <td className="px-4 py-3 whitespace-nowrap text-foreground">
                          {formatDate(log.createdAt)}
                        </td>
                        <td className="px-4 py-3">
                          <div className="font-medium text-foreground">{safeText(log.actorName)}</div>
                          <div className="text-xs text-muted-foreground">{safeText(log.actorEmail)}</div>
                        </td>
                        <td className="px-4 py-3">
                          <Badge variant="outline" className={`rounded-full ${actionBadgeClass(log.actionType)}`}>
                            {safeText(log.actionType)}
                          </Badge>
                        </td>
                        <td className="px-4 py-3 text-foreground">
                          {safeText(log.entityName)} #{safeText(log.entityId)}
                        </td>
                        <td className="max-w-[300px] truncate px-4 py-3 text-foreground">
                          {safeText(log.remarks)}
                        </td>
                        <td className="px-4 py-3">
                          <Button
                            variant="ghost"
                            size="sm"
                            className="rounded-xl text-primary hover:bg-primary/10 hover:text-primary"
                            onClick={() => setSelectedLog(log)}
                          >
                            <Eye className="mr-2 h-4 w-4" />
                            View
                          </Button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </ScrollArea>
            </div>
          )}

          <div className="mt-4 flex items-center justify-between gap-3">
            <div className="text-sm text-muted-foreground">
              Page {pageMeta.number + 1} of {pageMeta.totalPages || 1}
            </div>
            <div className="flex items-center gap-2">
              <Button
                variant="outline"
                size="sm"
                className="rounded-2xl border-border bg-card/80"
                disabled={page <= 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                <ChevronLeft className="mr-1 h-4 w-4" />
                Prev
              </Button>
              <Button
                variant="outline"
                size="sm"
                className="rounded-2xl border-border bg-card/80"
                disabled={pageMeta.totalPages === 0 || page >= pageMeta.totalPages - 1}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
                <ChevronRight className="ml-1 h-4 w-4" />
              </Button>
            </div>
          </div>
        </CardContent>
      </Card>

      <Dialog open={!!selectedLog} onOpenChange={(open) => !open && setSelectedLog(null)}>
        <DialogContent className="max-w-2xl rounded-3xl border-border bg-card text-card-foreground">
          <DialogHeader>
            <DialogTitle className="text-foreground">Log Details</DialogTitle>
            <DialogDescription className="text-muted-foreground">
              Detailed audit entry for department review.
            </DialogDescription>
          </DialogHeader>

          {selectedLog && (
            <div className="space-y-4">
              <div className="grid gap-3 md:grid-cols-2">
                <div className="rounded-2xl border border-border bg-muted/20 p-3">
                  <p className="text-xs text-muted-foreground">Actor</p>
                  <p className="mt-1 font-medium text-foreground">{safeText(selectedLog.actorName)}</p>
                  <p className="text-sm text-muted-foreground">{safeText(selectedLog.actorEmail)}</p>
                </div>
                <div className="rounded-2xl border border-border bg-muted/20 p-3">
                  <p className="text-xs text-muted-foreground">Timestamp</p>
                  <p className="mt-1 font-medium text-foreground">{formatDate(selectedLog.createdAt)}</p>
                </div>
                <div className="rounded-2xl border border-border bg-muted/20 p-3">
                  <p className="text-xs text-muted-foreground">Action</p>
                  <p className="mt-1 font-medium text-foreground">{safeText(selectedLog.actionType)}</p>
                </div>
                <div className="rounded-2xl border border-border bg-muted/20 p-3">
                  <p className="text-xs text-muted-foreground">Entity</p>
                  <p className="mt-1 font-medium text-foreground">
                    {safeText(selectedLog.entityName)} #{safeText(selectedLog.entityId)}
                  </p>
                </div>
              </div>

              <div className="grid gap-3 md:grid-cols-2">
                <div className="rounded-2xl border border-border bg-muted/20 p-3">
                  <p className="text-xs text-muted-foreground">Old Value</p>
                  <pre className="mt-2 overflow-auto whitespace-pre-wrap break-words text-sm text-foreground">
                    {safeText(selectedLog.oldValue)}
                  </pre>
                </div>
                <div className="rounded-2xl border border-border bg-muted/20 p-3">
                  <p className="text-xs text-muted-foreground">New Value</p>
                  <pre className="mt-2 overflow-auto whitespace-pre-wrap break-words text-sm text-foreground">
                    {safeText(selectedLog.newValue)}
                  </pre>
                </div>
              </div>

              <div className="rounded-2xl border border-border bg-muted/20 p-3">
                <p className="text-xs text-muted-foreground">Remarks</p>
                <p className="mt-1 text-sm text-foreground">{safeText(selectedLog.remarks)}</p>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
};

export default Logs;