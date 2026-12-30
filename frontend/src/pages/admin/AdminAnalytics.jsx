import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  AlertTriangle,
  ArrowUpRight,
  BadgeCheck,
  BarChart3,
  Clock3,
  FileText,
  RefreshCw,
  Users,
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

export default function AdminAnalytics() {
  const [summary, setSummary] = useState(null);
  const [recentComplaints, setRecentComplaints] = useState([]);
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
          api.get("/admin/dashboard/summary"),
          api.get("/admin/dashboard/recent-complaints"),
          api.get("/admin/dashboard/trend", { params: { months } }),
        ]);

        setSummary(summaryRes.data || null);
        setRecentComplaints(
          Array.isArray(recentRes.data) ? recentRes.data : []
        );
        setTrend(Array.isArray(trendRes.data) ? trendRes.data : []);
      } catch (e) {
        setError(
          e?.response?.data?.message ||
            e?.message ||
            "Failed to load department analytics."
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
        title: "Total Complaints",
        value: summary.totalComplaints ?? 0,
        description: "All complaints in department",
        icon: FileText,
      },
      {
        title: "Assigned Complaints",
        value: summary.assignedComplaints ?? 0,
        description: "Assigned to officers",
        icon: BadgeCheck,
      },
      {
        title: "Unassigned Complaints",
        value: summary.unassignedComplaints ?? 0,
        description: "Need officer allocation",
        icon: AlertTriangle,
      },
      {
        title: "Overdue Assignments",
        value: summary.overdueAssignments ?? 0,
        description: "Past due date",
        icon: Clock3,
      },
      {
        title: "Active Officers",
        value: summary.activeOfficers ?? 0,
        description: "Working officers",
        icon: Users,
      },
      {
        title: "Average Resolution",
        value: `${Number(summary.averageResolutionHours ?? 0).toFixed(1)}h`,
        description: "Mean closure time",
        icon: BarChart3,
      },
    ];
  }, [summary]);

  const complaintStatusData = summary?.complaintsByStatus || [];
  const complaintPriorityData = summary?.complaintsByPriority || [];
  const complaintCategoryData = useMemo(
    () =>
      (summary?.complaintsByCategory || []).map((item) => ({
        ...item,
        displayName: getCategoryLabel(item.name),
      })),
    [summary]
  );
  const topOfficers = summary?.topOfficers || [];

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Department Admin"
        title="Department Analytics"
        description="Review department workload, complaint status breakdown, officer performance, and resolution trends."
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
          <AlertTitle>Unable to load department analytics</AlertTitle>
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

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Pending"
              value={summary?.pendingComplaints ?? 0}
              description="Awaiting action"
              icon={AlertTriangle}
            />
            <StatCard
              title="In Progress"
              value={summary?.inProgressComplaints ?? 0}
              description="Currently being handled"
              icon={ArrowUpRight}
            />
            <StatCard
              title="Resolved"
              value={summary?.resolvedComplaints ?? 0}
              description="Successfully closed"
              icon={BadgeCheck}
            />
            <StatCard
              title="Feedback Avg"
              value={`${Number(summary?.averageFeedbackRating ?? 0).toFixed(1)} / 5`}
              description="Citizen satisfaction score"
              icon={Users}
            />
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Monthly Complaint Trend"
              description={`Complaint volume over the last ${months} months`}
            >
              {trend?.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={trend}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke="hsl(var(--border))"
                      />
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
                        name="Complaints"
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
                  description="No complaint trend recorded for this range."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaints by Status"
              description="Current status distribution"
            >
              {complaintStatusData.length ? (
                <div className="space-y-4">
                  <div className="h-[230px] w-full">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie
                          data={complaintStatusData}
                          dataKey="count"
                          nameKey="name"
                          innerRadius={58}
                          outerRadius={92}
                          paddingAngle={2}
                        >
                          {complaintStatusData.map((entry, index) => (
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
                    {complaintStatusData.map((entry) => (
                      <div
                        key={entry.name}
                        className="inline-flex items-center gap-1.5 rounded-md border border-border bg-surface-subtle px-2.5 py-1 text-xs"
                      >
                        <StatusBadge status={entry.name} />
                        <span className="font-semibold text-foreground">
                          {entry.count ?? 0}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              ) : (
                <EmptyState
                  title="No status breakdown"
                  description="Status breakdown will appear once complaints exist."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Complaints by Category"
              description="Category distribution in the department"
            >
              {complaintCategoryData.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={complaintCategoryData}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke="hsl(var(--border))"
                      />
                      <XAxis
                        dataKey="displayName"
                        tickMargin={8}
                        interval={0}
                        height={50}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 11 }}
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
                  title="No category data"
                  description="No category data recorded."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Priority Mix"
              description="Urgency breakdown across department workload"
            >
              {complaintPriorityData.length ? (
                <div className="space-y-3">
                  {complaintPriorityData.map((item) => {
                    const count = Number(item.count || 0);
                    const total = Number(summary?.totalComplaints || 1);
                    const pct = Math.min(100, (count / total) * 100);
                    return (
                      <div
                        key={item.name}
                        className="rounded-md border border-border bg-surface-subtle/50 p-3"
                      >
                        <div className="flex items-center justify-between text-sm">
                          <PriorityBadge priority={item.name} />
                          <span className="font-semibold text-foreground">
                            {item.count ?? 0}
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
                  title="No priority mix"
                  description="Priority breakdown is not available yet."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Top Officers"
              description="Officers handling active assignments"
            >
              {topOfficers.length ? (
                <div className="space-y-3">
                  {topOfficers.map((officer) => (
                    <div
                      key={officer.officerId}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex items-center justify-between gap-3">
                        <div>
                          <p className="text-sm font-semibold text-foreground">
                            {safeText(officer.officerName)}
                          </p>
                          <p className="text-xs text-muted-foreground">
                            Officer ID: {safeText(officer.officerId)}
                          </p>
                        </div>
                        <Badge variant="info">
                          {officer.activeAssignments ?? 0} active
                        </Badge>
                      </div>
                      <div className="mt-2.5 grid grid-cols-3 gap-2 text-xs text-muted-foreground">
                        <div className="rounded-sm border border-border bg-surface-subtle p-2">
                          Completed: {officer.completedAssignments ?? 0}
                        </div>
                        <div className="rounded-sm border border-border bg-surface-subtle p-2">
                          Overdue: {officer.overdueAssignments ?? 0}
                        </div>
                        <div className="rounded-sm border border-border bg-surface-subtle p-2">
                          Dept: {safeText(officer.departmentName)}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No officer ranking data"
                  description="Officer workload data is not available yet."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Recent Complaints"
              description="Latest complaints in your department"
              actions={
                <Button asChild variant="outline" size="sm">
                  <Link to="/admin/complaints">View All</Link>
                </Button>
              }
            >
              {recentComplaints.length ? (
                <div className="space-y-3">
                  {recentComplaints.map((c) => (
                    <div
                      key={c.complaintId}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex flex-wrap items-start justify-between gap-2">
                        <div className="min-w-0">
                          <p className="truncate text-sm font-semibold text-foreground">
                            {safeText(c.title)}
                          </p>
                          <p className="mt-0.5 text-xs text-muted-foreground">
                            {safeText(c.complaintId)} • {safeText(c.citizenName)}
                          </p>
                        </div>
                        <div className="flex flex-wrap gap-1.5">
                          <StatusBadge status={c.status} />
                          <PriorityBadge priority={c.priority} />
                        </div>
                      </div>
                      <div className="mt-2 flex flex-wrap items-center justify-between gap-2 border-t border-border pt-2 text-xs text-muted-foreground">
                        <span>
                          <CategoryLabel category={c.category} /> • Officer:{" "}
                          {safeText(c.officerName, "Unassigned")} •{" "}
                          {c.createdAt ? formatDate(c.createdAt) : "-"}
                        </span>
                        {c.complaintId ? (
                          <Link
                            to={`/admin/complaints/${c.complaintId}`}
                            className="font-medium text-primary hover:underline"
                          >
                            View
                          </Link>
                        ) : null}
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No recent complaints"
                  description="No recent complaints recorded."
                />
              )}
            </SectionPanel>
          </div>

          <SectionPanel
            title="Department Summary Indicators"
            description="Key workload and feedback totals"
          >
            <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                <p className="text-xs text-muted-foreground">Last Complaint</p>
                <p className="mt-1 text-sm font-semibold text-foreground">
                  {summary?.lastComplaintAt
                    ? formatDate(summary.lastComplaintAt)
                    : "-"}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                <p className="text-xs text-muted-foreground">Average Feedback</p>
                <p className="mt-1 text-lg font-semibold text-foreground">
                  {Number(summary?.averageFeedbackRating ?? 0).toFixed(1)} / 5
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                <p className="text-xs text-muted-foreground">Feedback Count</p>
                <p className="mt-1 text-lg font-semibold text-foreground">
                  {summary?.feedbackCount ?? 0}
                </p>
              </div>
              <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
                <p className="text-xs text-muted-foreground">Due Today</p>
                <p className="mt-1 text-lg font-semibold text-foreground">
                  {summary?.dueTodayAssignments ?? 0}
                </p>
              </div>
            </div>
          </SectionPanel>
        </>
      )}
    </div>
  );
}
