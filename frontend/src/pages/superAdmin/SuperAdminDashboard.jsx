import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  AlertTriangle,
  ArrowUpRight,
  BadgeCheck,
  BarChart3,
  Building2,
  ClipboardList,
  Clock3,
  RefreshCw,
  ScrollText,
  Users,
} from "lucide-react";
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  PieChart,
  Pie,
  Cell,
  Legend,
} from "recharts";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import StatCard from "@/components/StatCard";
import {
  CategoryLabel,
  EmptyState,
  PageHeading,
  PriorityBadge,
  SectionPanel,
  StatusBadge,
} from "@/components/common";
import { api } from "@/services/api";

const CHART_COLORS = [
  "hsl(var(--chart-1))",
  "hsl(var(--chart-2))",
  "hsl(var(--chart-3))",
  "hsl(var(--chart-4))",
  "hsl(var(--chart-5))",
];

const tooltipStyle = {
  backgroundColor: "hsl(var(--card))",
  border: "1px solid hsl(var(--border))",
  borderRadius: "6px",
  color: "hsl(var(--foreground))",
  fontSize: "12px",
};

const QUICK_ACTIONS = [
  { label: "All Complaints", icon: ClipboardList, to: "/super-admin/complaints" },
  { label: "Manage Users", icon: Users, to: "/super-admin/users" },
  { label: "Departments", icon: Building2, to: "/super-admin/departments" },
  { label: "Officers Roster", icon: BadgeCheck, to: "/super-admin/officers" },
  { label: "System Analytics", icon: BarChart3, to: "/super-admin/analytics" },
  { label: "Review Audit Logs", icon: ScrollText, to: "/super-admin/logs" },
];

function formatNumber(value) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "0";
  }
  return new Intl.NumberFormat("en-IN").format(Number(value));
}

function formatDateTime(value) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "—";
  return new Intl.DateTimeFormat("en-IN", {
    day: "numeric",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(date);
}

function normalizeTrendData(trend = []) {
  return trend.map((item) => ({
    month: item.month,
    complaints: item.count ?? 0,
  }));
}

function normalizePieData(list = []) {
  return list.map((item) => ({
    name: item.name,
    value: item.count ?? 0,
  }));
}

function DashboardSkeleton() {
  return (
    <div className="space-y-6">
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <Skeleton key={i} className="h-28 w-full rounded-lg" />
        ))}
      </div>
      <div className="grid gap-6 xl:grid-cols-3">
        <Skeleton className="h-80 w-full rounded-lg xl:col-span-2" />
        <Skeleton className="h-80 w-full rounded-lg" />
      </div>
      <Skeleton className="h-72 w-full rounded-lg" />
    </div>
  );
}

export default function SuperAdminDashboard() {
  const [summary, setSummary] = useState(null);
  const [recentComplaints, setRecentComplaints] = useState([]);
  const [trend, setTrend] = useState([]);
  const [months, setMonths] = useState(6);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const fetchData = useCallback(
    async (isRefresh = false) => {
      try {
        setError("");
        if (isRefresh) setRefreshing(true);
        else setLoading(true);

        const [summaryRes, recentRes, trendRes] = await Promise.all([
          api.get("/super-admin/dashboard/summary"),
          api.get("/super-admin/dashboard/recent-complaints"),
          api.get(`/super-admin/dashboard/trend?months=${months}`),
        ]);

        setSummary(summaryRes.data || null);
        setRecentComplaints(Array.isArray(recentRes.data) ? recentRes.data : []);
        setTrend(Array.isArray(trendRes.data) ? trendRes.data : []);
      } catch (err) {
        setError(
          err?.message || "Something went wrong while loading the dashboard."
        );
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [months]
  );

  useEffect(() => {
    fetchData(false);
  }, [fetchData]);

  const stats = useMemo(() => {
    if (!summary) return [];

    return [
      {
        title: "Total Complaints",
        value: formatNumber(summary.totalComplaints),
        icon: ClipboardList,
        description: `Pending: ${formatNumber(summary.pendingComplaints)} | Resolved: ${formatNumber(summary.resolvedComplaints)}`,
      },
      {
        title: "Total Users",
        value: formatNumber(summary.totalUsers),
        icon: Users,
        description: `Citizens: ${formatNumber(summary.totalCitizens)} | Officers: ${formatNumber(summary.totalOfficers)}`,
      },
      {
        title: "Assigned Complaints",
        value: formatNumber(summary.assignedComplaints),
        icon: BadgeCheck,
        description: `Unassigned: ${formatNumber(summary.unassignedComplaints)}`,
      },
      {
        title: "Average Resolution",
        value:
          summary.averageResolutionHours != null
            ? `${Number(summary.averageResolutionHours).toFixed(1)}h`
            : "0h",
        icon: Clock3,
        description: `Overdue: ${formatNumber(summary.overdueAssignments)} | Due today: ${formatNumber(summary.dueTodayAssignments)}`,
      },
    ];
  }, [summary]);

  const complaintStatus = useMemo(() => {
    if (summary?.complaintsByStatus?.length) {
      return normalizePieData(summary.complaintsByStatus);
    }
    return [
      { name: "PENDING", value: summary?.pendingComplaints ?? 0 },
      { name: "IN_PROGRESS", value: summary?.inProgressComplaints ?? 0 },
      { name: "RESOLVED", value: summary?.resolvedComplaints ?? 0 },
      { name: "REJECTED", value: summary?.rejectedComplaints ?? 0 },
    ].filter((item) => item.value > 0);
  }, [summary]);

  const complaintsByDepartment = useMemo(
    () => normalizePieData(summary?.complaintsByDepartment || []),
    [summary]
  );
  const monthlyTrend = useMemo(() => normalizeTrendData(trend), [trend]);
  const topOfficers = summary?.topOfficers || [];
  const topDepartments = summary?.topDepartments || [];

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="System Overview"
        description="Monitor portal-wide complaints, user accounts, department capacity, and recent activity."
        actions={
          <>
            <Button
              type="button"
              variant={months === 6 ? "secondary-blue" : "outline"}
              size="sm"
              onClick={() => setMonths(6)}
            >
              <span>6M</span>
            </Button>
            <Button
              type="button"
              variant={months === 12 ? "secondary-blue" : "outline"}
              size="sm"
              onClick={() => setMonths(12)}
            >
              <span>12M</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => fetchData(true)}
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

      {loading ? (
        <DashboardSkeleton />
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load dashboard</AlertTitle>
          <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <span>{error}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => fetchData(false)}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            {stats.map((item) => (
              <StatCard
                key={item.title}
                icon={item.icon}
                title={item.title}
                value={item.value}
                description={item.description}
              />
            ))}
          </div>

          <div className="grid gap-6 xl:grid-cols-3">
            <SectionPanel
              title="Complaint Trend"
              description={`Monthly complaints registered across the portal (${months} months)`}
              className="xl:col-span-2"
            >
              {monthlyTrend.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={monthlyTrend}>
                      <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                      <XAxis
                        dataKey="month"
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <YAxis
                        allowDecimals={false}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <Tooltip contentStyle={tooltipStyle} />
                      <Bar
                        dataKey="complaints"
                        fill="hsl(var(--chart-1))"
                        radius={[4, 4, 0, 0]}
                      />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No trend data available"
                  description="Monthly complaint trend records will appear once complaints are registered."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaint Status"
              description="Current distribution of complaint progress"
            >
              {complaintStatus.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={complaintStatus}
                        dataKey="value"
                        nameKey="name"
                        outerRadius={86}
                        innerRadius={52}
                        paddingAngle={3}
                      >
                        {complaintStatus.map((entry, index) => (
                          <Cell
                            key={entry.name || index}
                            fill={CHART_COLORS[index % CHART_COLORS.length]}
                          />
                        ))}
                      </Pie>
                      <Tooltip contentStyle={tooltipStyle} />
                      <Legend wrapperStyle={{ fontSize: "12px" }} />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No status distribution"
                  description="Status totals will appear once complaint records exist."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Department Load"
              description="Complaints recorded per department"
            >
              {complaintsByDepartment.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={complaintsByDepartment} layout="vertical">
                      <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                      <XAxis
                        type="number"
                        allowDecimals={false}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <YAxis
                        type="category"
                        dataKey="name"
                        width={110}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <Tooltip contentStyle={tooltipStyle} />
                      <Bar
                        dataKey="value"
                        fill="hsl(var(--chart-2))"
                        radius={[0, 4, 4, 0]}
                      />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No department volume data"
                  description="Department distribution will appear when complaints are categorized."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Top Officers"
              description="Active assignment workload across departments"
            >
              {topOfficers.length ? (
                <div className="space-y-3">
                  {topOfficers.map((officer, index) => {
                    const assignedCount = Number(
                      officer.activeAssignments ??
                        officer.assigned ??
                        officer.totalAssigned ??
                        officer.count ??
                        0
                    );
                    const completedCount = officer.completedAssignments;
                    const deptLabel = officer.departmentName || officer.department;

                    return (
                      <div
                        key={officer.officerId || officer.name || officer.officerName || index}
                        className="rounded-md border border-border bg-background p-3.5"
                      >
                        <div className="flex flex-wrap items-start justify-between gap-2">
                          <div className="min-w-0">
                            <p className="font-medium text-foreground">
                              {officer.officerName || officer.name || "—"}
                            </p>
                            {deptLabel ? (
                              <p className="mt-0.5 text-xs text-muted-foreground">
                                {deptLabel}
                              </p>
                            ) : null}
                          </div>
                          <div className="flex items-center gap-2 text-xs">
                            <Badge variant="info">{assignedCount} active</Badge>
                            {completedCount != null ? (
                              <Badge variant="success">
                                {formatNumber(completedCount)} resolved
                              </Badge>
                            ) : null}
                          </div>
                        </div>

                        <div className="mt-2.5 h-1.5 w-full rounded-sm bg-muted">
                          <div
                            className="h-1.5 rounded-sm bg-primary"
                            style={{
                              width: `${Math.min((assignedCount / 25) * 100, 100)}%`,
                            }}
                          />
                        </div>
                      </div>
                    );
                  })}
                </div>
              ) : (
                <EmptyState
                  title="No officer analytics available"
                  description="Officer workload metrics will appear once complaints are assigned."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-3">
            <SectionPanel
              title="Recent Complaints"
              description="Latest grievance submissions recorded across the system"
              className="xl:col-span-2"
              actions={
                <Button asChild variant="outline" size="sm">
                  <Link to="/super-admin/complaints">
                    <span>View All</span>
                    <ArrowUpRight className="h-3.5 w-3.5" aria-hidden="true" />
                  </Link>
                </Button>
              }
            >
              {recentComplaints.length ? (
                <div className="space-y-3">
                  {recentComplaints.map((complaint, index) => (
                    <div
                      key={complaint.complaintId || index}
                      className="rounded-md border border-border bg-background p-4"
                    >
                      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                        <div className="min-w-0 space-y-1">
                          <div className="flex flex-wrap items-center gap-2">
                            <span className="font-mono text-xs font-medium text-muted-foreground">
                              {complaint.complaintId || "—"}
                            </span>
                            {complaint.category ? (
                              <CategoryLabel
                                category={complaint.category}
                                className="text-xs text-muted-foreground"
                              />
                            ) : null}
                            {complaint.department ? (
                              <Badge variant="neutral">{complaint.department}</Badge>
                            ) : null}
                          </div>

                          <p className="font-medium text-foreground">
                            {complaint.title || complaint.complaintId || "Complaint"}
                          </p>

                          <p className="text-xs text-muted-foreground">
                            Citizen: {complaint.citizenName || "—"}
                            {complaint.officerName ? ` | Officer: ${complaint.officerName}` : ""}
                            {complaint.createdAt
                              ? ` | Created: ${formatDateTime(complaint.createdAt)}`
                              : ""}
                          </p>
                        </div>

                        <div className="flex shrink-0 flex-wrap items-center gap-2">
                          <StatusBadge status={complaint.status} />
                          <PriorityBadge priority={complaint.priority} />
                          {complaint.complaintId ? (
                            <Button asChild variant="outline" size="sm">
                              <Link to={`/super-admin/complaints/${complaint.complaintId}`}>
                                Inspect
                              </Link>
                            </Button>
                          ) : null}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No recent complaints"
                  description="Recent complaints will appear here as citizens file them."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Administrative Sections"
              description="Navigate to active control-center modules"
            >
              <div className="space-y-2.5">
                {QUICK_ACTIONS.map((action) => {
                  const IconComponent = action.icon;
                  return (
                    <Button
                      key={action.to}
                      asChild
                      variant="outline"
                      className="h-10 w-full justify-start"
                    >
                      <Link to={action.to}>
                        <IconComponent className="h-4 w-4 text-primary" aria-hidden="true" />
                        <span>{action.label}</span>
                      </Link>
                    </Button>
                  );
                })}
              </div>

              <div className="mt-4 rounded-md border border-border bg-surface-subtle/60 p-3 text-xs text-muted-foreground">
                <p className="flex items-center gap-1.5 font-medium text-foreground">
                  <AlertTriangle className="h-3.5 w-3.5 text-warning" aria-hidden="true" />
                  <span>System Settings unavailable</span>
                </p>
                <p className="mt-1 leading-5">
                  No `/super-admin/settings` route or configuration endpoint is
                  present in this build.
                </p>
              </div>
            </SectionPanel>
          </div>

          {topDepartments.length > 0 ? (
            <SectionPanel
              title="Top Departments"
              description="Departments with the highest complaint volume"
            >
              <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
                {topDepartments.map((dept, index) => (
                  <div
                    key={dept.departmentId || dept.departmentName || dept.name || index}
                    className="rounded-md border border-border bg-background p-4"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <p className="truncate font-semibold text-foreground">
                        {dept.departmentName || dept.name || "—"}
                      </p>
                      <Building2 className="h-4 w-4 shrink-0 text-primary" aria-hidden="true" />
                    </div>
                    <p className="mt-2 text-2xl font-bold text-foreground">
                      {formatNumber(dept.complaintCount ?? dept.count ?? dept.value ?? 0)}
                    </p>
                    <div className="mt-1 flex flex-wrap gap-x-3 gap-y-1 text-xs text-muted-foreground">
                      {dept.activeComplaints != null ? (
                        <span>Active: {formatNumber(dept.activeComplaints)}</span>
                      ) : null}
                      {dept.resolvedComplaints != null ? (
                        <span>Resolved: {formatNumber(dept.resolvedComplaints)}</span>
                      ) : null}
                      {dept.rating != null ? (
                        <span>Rating: {Number(dept.rating).toFixed(1)}</span>
                      ) : null}
                    </div>
                  </div>
                ))}
              </div>
            </SectionPanel>
          ) : null}
        </>
      )}
    </div>
  );
}
