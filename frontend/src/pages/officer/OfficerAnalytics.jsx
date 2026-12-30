import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  AlertTriangle,
  ArrowUpRight,
  BadgeCheck,
  BarChart3,
  CheckCircle2,
  Clock3,
  FileText,
  RefreshCw,
} from "lucide-react";
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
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
import { getCategoryLabel } from "@/constants/complaintEnums";
import { formatDate } from "@/utils/formatDate";
import { api } from "@/services/api";

const safeText = (value, fallback = "-") =>
  value === null || value === undefined || value === "" ? fallback : String(value);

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

export default function OfficerAnalytics() {
  const [summary, setSummary] = useState(null);
  const [recentAssignments, setRecentAssignments] = useState([]);
  const [trend, setTrend] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");
  const [months, setMonths] = useState(6);

  const loadData = useCallback(
    async (refresh = false) => {
      try {
        setError("");
        if (refresh) setRefreshing(true);
        else setLoading(true);

        const [summaryRes, recentRes, trendRes] = await Promise.all([
          api.get("/officer/dashboard/summary"),
          api.get("/officer/dashboard/recent-assignments"),
          api.get("/officer/dashboard/trend", { params: { months } }),
        ]);

        setSummary(summaryRes.data || null);
        setRecentAssignments(
          Array.isArray(recentRes.data) ? recentRes.data : []
        );
        setTrend(Array.isArray(trendRes.data) ? trendRes.data : []);
      } catch (e) {
        setError(
          e?.response?.data?.message ||
            e?.message ||
            "Failed to load officer analytics."
        );
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [months]
  );

  useEffect(() => {
    loadData(false);
  }, [loadData]);

  const cards = useMemo(() => {
    if (!summary) return [];
    return [
      {
        title: "Total Assigned",
        value: summary.totalAssigned ?? 0,
        description: "All assignments received",
        icon: FileText,
      },
      {
        title: "Active Assignments",
        value: summary.activeAssignments ?? 0,
        description: "Work currently in progress",
        icon: ArrowUpRight,
      },
      {
        title: "Pending Assignments",
        value: summary.pendingAssignments ?? 0,
        description: "Awaiting action",
        icon: AlertTriangle,
      },
      {
        title: "Accepted Assignments",
        value: summary.acceptedAssignments ?? 0,
        description: "Accepted by you",
        icon: BadgeCheck,
      },
      {
        title: "Completed Assignments",
        value: summary.completedAssignments ?? 0,
        description: "Resolved and closed",
        icon: CheckCircle2,
      },
      {
        title: "Overdue Assignments",
        value: summary.overdueAssignments ?? 0,
        description: "Past due date",
        icon: Clock3,
      },
    ];
  }, [summary]);

  const assignmentStatusData = summary?.assignmentsByStatus || [];
  const priorityData = summary?.complaintsByPriority || [];
  const categoryData = summary?.complaintsByCategory || [];
  const monthlyTrend = trend?.length ? trend : summary?.monthlyTrend || [];
  const percentValue = (value) => `${Number(value ?? 0).toFixed(2)}%`;

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Officer Portal"
        title="Officer Analytics"
        description="Review assignment workload, acceptance and completion metrics, priority mix, and monthly trends."
        actions={
          <>
            <Button
              type="button"
              variant={months === 6 ? "secondary-blue" : "outline"}
              size="sm"
              onClick={() => setMonths(6)}
            >
              <Clock3 className="h-4 w-4" aria-hidden="true" />
              <span>6 Months</span>
            </Button>
            <Button
              type="button"
              variant={months === 12 ? "secondary-blue" : "outline"}
              size="sm"
              onClick={() => setMonths(12)}
            >
              <BarChart3 className="h-4 w-4" aria-hidden="true" />
              <span>12 Months</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => loadData(true)}
              disabled={refreshing || loading}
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
        <div className="space-y-6">
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <Skeleton key={i} className="h-24 w-full" />
            ))}
          </div>
          <div className="grid gap-4 xl:grid-cols-2">
            <Skeleton className="h-72 w-full" />
            <Skeleton className="h-72 w-full" />
          </div>
        </div>
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load analytics</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => loadData(false)}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      ) : (
        <>
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
            {cards.map((card) => (
              <StatCard key={card.title} {...card} />
            ))}
          </div>

          <div className="grid gap-4 sm:grid-cols-3">
            <StatCard
              title="Acceptance Rate"
              value={percentValue(summary?.acceptanceRate)}
              description="Accepted vs assigned"
              icon={BadgeCheck}
            />
            <StatCard
              title="Completion Rate"
              value={percentValue(summary?.completionRate)}
              description="Completed vs assigned"
              icon={CheckCircle2}
            />
            <StatCard
              title="Avg Acceptance Time"
              value={`${Number(summary?.averageAcceptanceHours ?? 0).toFixed(1)}h`}
              description="Mean time to accept"
              icon={Clock3}
            />
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Monthly Assignment Trend"
              description={`Assignments received over the last ${months} months`}
            >
              {monthlyTrend?.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={monthlyTrend}>
                      <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                      <XAxis
                        dataKey="month"
                        tickMargin={8}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                        stroke="hsl(var(--border))"
                      />
                      <YAxis
                        allowDecimals={false}
                        tickMargin={8}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                        stroke="hsl(var(--border))"
                      />
                      <Tooltip contentStyle={tooltipStyle} />
                      <Line
                        type="monotone"
                        dataKey="count"
                        name="Assignments"
                        stroke="hsl(var(--primary))"
                        strokeWidth={2}
                        dot={{ r: 3, fill: "hsl(var(--primary))" }}
                      />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No trend data"
                  description="No assignment trend data recorded for this range."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Assignments by Status"
              description="Distribution across assignment states"
            >
              {assignmentStatusData.length ? (
                <div className="space-y-4">
                  <div className="h-[230px] w-full">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie
                          data={assignmentStatusData}
                          dataKey="count"
                          nameKey="name"
                          innerRadius={58}
                          outerRadius={92}
                          paddingAngle={2}
                        >
                          {assignmentStatusData.map((entry, index) => (
                            <Cell
                              key={`status-${entry.name}-${index}`}
                              fill={CHART_COLORS[index % CHART_COLORS.length]}
                            />
                          ))}
                        </Pie>
                        <Tooltip contentStyle={tooltipStyle} />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                  <div className="flex flex-wrap gap-2 border-t border-border pt-3">
                    {assignmentStatusData.map((entry) => (
                      <Badge key={entry.name} variant="outline">
                        {entry.name}: {entry.count ?? 0}
                      </Badge>
                    ))}
                  </div>
                </div>
              ) : (
                <EmptyState
                  title="No status breakdown"
                  description="Assignment status statistics are not available yet."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Complaints by Priority"
              description="Priority distribution in your assignments"
            >
              {priorityData.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={priorityData}>
                      <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                      <XAxis
                        dataKey="name"
                        tickMargin={8}
                        interval={0}
                        height={44}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                        stroke="hsl(var(--border))"
                      />
                      <YAxis
                        allowDecimals={false}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                        stroke="hsl(var(--border))"
                      />
                      <Tooltip contentStyle={tooltipStyle} />
                      <Bar
                        dataKey="count"
                        name="Complaints"
                        fill="hsl(var(--secondary-blue))"
                        radius={[4, 4, 0, 0]}
                      />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No priority breakdown"
                  description="No priority data recorded."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Workload by Category"
              description="Assigned complaint counts across service categories"
            >
              {categoryData.length ? (
                <div className="space-y-3">
                  {categoryData.map((item) => {
                    const count = Number(item.count || 0);
                    const total = Number(summary?.totalAssigned || 1);
                    const pct = Math.min(100, (count / total) * 100);
                    return (
                      <div
                        key={item.name}
                        className="rounded-md border border-border bg-surface-subtle/50 p-3"
                      >
                        <div className="flex items-center justify-between text-sm">
                          <span className="font-medium text-foreground">
                            {getCategoryLabel(item.name)}
                          </span>
                          <span className="font-semibold text-foreground">
                            {safeText(item.count, 0)}
                          </span>
                        </div>
                        <div className="mt-2 h-2 w-full overflow-hidden rounded-sm bg-muted">
                          <div
                            className="h-full bg-primary"
                            style={{ width: `${pct}%` }}
                          />
                        </div>
                      </div>
                    );
                  })}
                </div>
              ) : (
                <EmptyState
                  title="No category data"
                  description="Category statistics are not available yet."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Recent Assignments"
              description="Latest assignments received by you"
              actions={
                <Button asChild variant="outline" size="sm">
                  <Link to="/officer/assigned">View All Assigned</Link>
                </Button>
              }
            >
              {recentAssignments.length ? (
                <div className="space-y-3">
                  {recentAssignments.map((a, index) => (
                    <div
                      key={a.assignmentId || a.complaintId || index}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex flex-wrap items-start justify-between gap-2">
                        <div className="min-w-0">
                          <p className="truncate text-sm font-semibold text-foreground">
                            {safeText(a.title || a.complaintTitle || a.complaintNo)}
                          </p>
                          <p className="mt-0.5 text-xs text-muted-foreground">
                            {safeText(a.complaintId || a.assignmentId)} •{" "}
                            {safeText(a.citizenName || a.departmentName)}
                          </p>
                        </div>
                        <div className="flex flex-wrap gap-1.5">
                          <StatusBadge status={a.status} />
                          <PriorityBadge priority={a.priority} />
                        </div>
                      </div>
                      <div className="mt-2 flex flex-wrap items-center justify-between gap-2 border-t border-border pt-2 text-xs text-muted-foreground">
                        <span>
                          <CategoryLabel category={a.category} /> •{" "}
                          {a.createdAt ? formatDate(a.createdAt) : "-"}
                        </span>
                        {a.complaintId ? (
                          <Link
                            to={`/officer/complaints/${a.complaintId}`}
                            className="font-medium text-primary hover:underline"
                          >
                            Manage
                          </Link>
                        ) : null}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No recent assignments"
                  description="Assigned complaints will appear here."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Performance Indicators"
              description="Assignment activity and feedback metrics"
            >
              <div className="grid gap-3 sm:grid-cols-2">
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                  <p className="text-xs text-muted-foreground">
                    Accepted Assignments
                  </p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {summary?.acceptedAssignments ?? 0}
                  </p>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                  <p className="text-xs text-muted-foreground">
                    Rejected Assignments
                  </p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {summary?.rejectedAssignments ?? 0}
                  </p>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                  <p className="text-xs text-muted-foreground">Due Today</p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {summary?.dueTodayAssignments ?? 0}
                  </p>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                  <p className="text-xs text-muted-foreground">Feedback Count</p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {summary?.feedbackCount ?? 0}
                  </p>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                  <p className="text-xs text-muted-foreground">
                    Average Feedback
                  </p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {Number(summary?.averageFeedbackRating ?? 0).toFixed(1)} / 5
                  </p>
                </div>
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                  <p className="text-xs text-muted-foreground">
                    Last Assignment
                  </p>
                  <p className="mt-1 text-sm font-semibold text-foreground">
                    {summary?.lastAssignmentAt
                      ? formatDate(summary.lastAssignmentAt)
                      : "-"}
                  </p>
                </div>
              </div>
            </SectionPanel>
          </div>
        </>
      )}
    </div>
  );
}
