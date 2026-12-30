import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  AlertTriangle,
  ArrowUpRight,
  BarChart3,
  Bell,
  Building2,
  CheckCircle2,
  ClipboardList,
  Clock3,
  FileText,
  RefreshCw,
  ShieldCheck,
  Star,
  UserCog,
  Users,
  XCircle,
} from "lucide-react";
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  LineChart,
  Line,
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
import { getCategoryLabel } from "@/constants/complaintEnums";
import { api } from "@/services/api";
import { formatDate } from "@/utils/formatDate";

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

export default function AdminDashboard() {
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
            "Failed to load department admin dashboard."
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
        icon: ClipboardList,
      },
      {
        title: "Pending",
        value: summary.pendingComplaints ?? 0,
        description: "Waiting for action",
        icon: AlertTriangle,
      },
      {
        title: "In Progress",
        value: summary.inProgressComplaints ?? 0,
        description: "Currently being handled",
        icon: ArrowUpRight,
      },
      {
        title: "Resolved",
        value: summary.resolvedComplaints ?? 0,
        description: "Successfully closed",
        icon: CheckCircle2,
      },
      {
        title: "Rejected",
        value: summary.rejectedComplaints ?? 0,
        description: "Closed or rejected",
        icon: XCircle,
      },
      {
        title: "Total Officers",
        value: summary.totalOfficers ?? 0,
        description: "Officers in department",
        icon: Users,
      },
      {
        title: "Active Officers",
        value: summary.activeOfficers ?? 0,
        description: "Currently active",
        icon: ShieldCheck,
      },
      {
        title: "Assigned",
        value: summary.assignedComplaints ?? 0,
        description: "Assigned to officers",
        icon: UserCog,
      },
      {
        title: "Unassigned",
        value: summary.unassignedComplaints ?? 0,
        description: "Awaiting assignment",
        icon: Building2,
      },
      {
        title: "Overdue",
        value: summary.overdueAssignments ?? 0,
        description: "Past deadline",
        icon: Clock3,
      },
      {
        title: "Due Today",
        value: summary.dueTodayAssignments ?? 0,
        description: "Due today",
        icon: Bell,
      },
      {
        title: "Feedback Count",
        value: summary.feedbackCount ?? 0,
        description: "Citizen feedback entries",
        icon: Star,
      },
    ];
  }, [summary]);

  const statusData = summary?.complaintsByStatus || [];
  const priorityData = summary?.complaintsByPriority || [];
  const categoryData = useMemo(
    () =>
      (summary?.complaintsByCategory || []).map((item) => ({
        ...item,
        displayName: getCategoryLabel(item.name),
      })),
    [summary]
  );
  const monthlyTrend = trend?.length ? trend : summary?.monthlyTrend || [];
  const topOfficers = summary?.topOfficers || [];

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Department Admin"
        title="Department Dashboard"
        description="Monitor department complaints, officer roster workload, resolution trends, and recent activity."
        actions={
          <>
            <Button asChild variant="outline" size="sm">
              <Link to="/admin/complaints">
                <ClipboardList className="h-4 w-4" aria-hidden="true" />
                <span>Department Complaints</span>
              </Link>
            </Button>
            <Button asChild variant="outline" size="sm">
              <Link to="/admin/officers">
                <Users className="h-4 w-4" aria-hidden="true" />
                <span>Officers</span>
              </Link>
            </Button>
            <Button asChild variant="outline" size="sm">
              <Link to="/admin/analytics">
                <BarChart3 className="h-4 w-4" aria-hidden="true" />
                <span>Analytics</span>
              </Link>
            </Button>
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
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {Array.from({ length: 8 }).map((_, i) => (
            <Skeleton key={i} className="h-24 w-full" />
          ))}
        </div>
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load department dashboard</AlertTitle>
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
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            {cards.map((item) => (
              <StatCard key={item.title} {...item} />
            ))}
          </div>

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Average Resolution"
              value={`${Number(summary?.averageResolutionHours ?? 0).toFixed(1)}h`}
              description="Mean resolution time"
              icon={Clock3}
            />
            <StatCard
              title="Average Feedback"
              value={`${Number(summary?.averageFeedbackRating ?? 0).toFixed(1)} / 5`}
              description="Citizen satisfaction rating"
              icon={Star}
            />
            <StatCard
              title="Last Complaint"
              value={
                summary?.lastComplaintAt ? formatDate(summary.lastComplaintAt) : "-"
              }
              description="Most recent submission"
              icon={FileText}
            />
            <StatCard
              title="Unassigned Queue"
              value={summary?.unassignedComplaints ?? 0}
              description="Pending officer assignment"
              icon={Building2}
            />
          </div>

          {/* Trend & Status */}
          <div className="grid min-w-0 gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Monthly Complaint Trend"
              description={`Department complaint volume over the last ${months} months`}
            >
              {monthlyTrend?.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={monthlyTrend}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke="hsl(var(--border))"
                      />
                      <XAxis
                        dataKey="month"
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                        stroke="hsl(var(--border))"
                      />
                      <YAxis
                        allowDecimals={false}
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
                  description="No complaint volume recorded in this period."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaints by Status"
              description="Department complaint breakdown"
            >
              {statusData.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={statusData}
                        dataKey="count"
                        nameKey="name"
                        innerRadius={58}
                        outerRadius={92}
                        paddingAngle={2}
                      >
                        {statusData.map((entry, index) => (
                          <Cell
                            key={`status-${entry.name}-${index}`}
                            fill={CHART_COLORS[index % CHART_COLORS.length]}
                          />
                        ))}
                      </Pie>
                      <Tooltip contentStyle={tooltipStyle} />
                      <Legend />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No status breakdown"
                  description="Status metrics are not available yet."
                />
              )}
            </SectionPanel>
          </div>

          {/* Priority & Category */}
          <div className="grid min-w-0 gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Complaints by Priority"
              description="Urgency distribution across department complaints"
            >
              {priorityData.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={priorityData}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke="hsl(var(--border))"
                      />
                      <XAxis
                        dataKey="name"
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
                        fill="hsl(var(--primary))"
                        radius={[4, 4, 0, 0]}
                      />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No priority data"
                  description="No priority breakdown recorded."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaints by Category"
              description="Distribution across service categories"
            >
              {categoryData.length ? (
                <div className="h-[280px] w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={categoryData}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke="hsl(var(--border))"
                      />
                      <XAxis
                        dataKey="displayName"
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 11 }}
                        stroke="hsl(var(--border))"
                        interval={0}
                        height={50}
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
                  description="No category breakdown recorded."
                />
              )}
            </SectionPanel>
          </div>

          {/* Officer Workload & Recent Complaints */}
          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Officer Workload"
              description="Officers handling active department assignments"
              actions={
                <Button asChild variant="outline" size="sm">
                  <Link to="/admin/officers">All Officers</Link>
                </Button>
              }
            >
              {topOfficers.length ? (
                <div className="space-y-3">
                  {topOfficers.map((officer, index) => (
                    <div
                      key={officer.officerId || index}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <p className="text-sm font-semibold text-foreground">
                            {safeText(officer.officerName)}
                          </p>
                          <p className="text-xs text-muted-foreground">
                            Officer ID: {safeText(officer.officerId)}
                          </p>
                        </div>
                        <Badge variant="info">
                          {safeText(officer.activeAssignments, 0)} active
                        </Badge>
                      </div>
                      <div className="mt-3 grid grid-cols-3 gap-2 text-xs">
                        <div className="rounded-sm border border-border bg-surface-subtle p-2">
                          <span className="text-muted-foreground">Completed: </span>
                          <span className="font-semibold text-foreground">
                            {safeText(officer.completedAssignments, 0)}
                          </span>
                        </div>
                        <div className="rounded-sm border border-border bg-surface-subtle p-2">
                          <span className="text-muted-foreground">Overdue: </span>
                          <span className="font-semibold text-foreground">
                            {safeText(officer.overdueAssignments, 0)}
                          </span>
                        </div>
                        <div className="rounded-sm border border-border bg-surface-subtle p-2">
                          <span className="text-muted-foreground">Active: </span>
                          <span className="font-semibold text-foreground">
                            {safeText(officer.activeAssignments, 0)}
                          </span>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No officer workload data"
                  description="Officer workload statistics will appear once assignments exist."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Recent Department Complaints"
              description="Latest complaints registered for your department"
              actions={
                <Button asChild variant="outline" size="sm">
                  <Link to="/admin/complaints">View All</Link>
                </Button>
              }
            >
              {recentComplaints.length ? (
                <div className="space-y-3">
                  {recentComplaints.map((c, index) => (
                    <div
                      key={c.complaintId || index}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex flex-wrap items-start justify-between gap-2">
                        <div className="min-w-0">
                          <p className="truncate text-sm font-semibold text-foreground">
                            {safeText(c.title)}
                          </p>
                          <p className="mt-0.5 text-xs text-muted-foreground">
                            {safeText(c.complaintId)} •{" "}
                            <CategoryLabel category={c.category} />
                          </p>
                        </div>
                        <div className="flex flex-wrap gap-1.5">
                          <StatusBadge status={c.status} />
                          <PriorityBadge priority={c.priority} />
                        </div>
                      </div>
                      <div className="mt-2 flex flex-wrap items-center justify-between gap-2 border-t border-border pt-2 text-xs text-muted-foreground">
                        <span>
                          Citizen: {safeText(c.citizenName)} • Officer:{" "}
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
                  description="Department complaints will appear here."
                />
              )}
            </SectionPanel>
          </div>
        </>
      )}
    </div>
  );
}
