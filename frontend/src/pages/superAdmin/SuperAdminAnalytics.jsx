import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  AlertTriangle,
  ArrowUpRight,
  BadgeCheck,
  BarChart3,
  Building2,
  Clock3,
  FileText,
  Gauge,
  RefreshCw,
  ShieldCheck,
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
import { formatDate } from "@/utils/formatDate";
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

const safeText = (value, fallback = "-") =>
  value === null || value === undefined || value === "" ? fallback : String(value);

const percent = (value) => {
  if (value === null || value === undefined || Number.isNaN(Number(value))) return "0%";
  const num = Number(value);
  if (num <= 1) return `${(num * 100).toFixed(0)}%`;
  return `${num.toFixed(0)}%`;
};

function AnalyticsSkeleton() {
  return (
    <div className="space-y-6">
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {Array.from({ length: 6 }).map((_, i) => (
          <Skeleton key={i} className="h-28 w-full rounded-lg" />
        ))}
      </div>
      <div className="grid gap-6 xl:grid-cols-2">
        <Skeleton className="h-80 w-full rounded-lg" />
        <Skeleton className="h-80 w-full rounded-lg" />
      </div>
    </div>
  );
}

export default function SuperAdminAnalytics() {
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
          api.get("/super-admin/dashboard/summary"),
          api.get("/super-admin/dashboard/recent-complaints"),
          api.get("/super-admin/dashboard/trend", { params: { months } }),
        ]);

        setSummary(summaryRes.data || null);
        setRecentComplaints(Array.isArray(recentRes.data) ? recentRes.data : []);
        setTrend(Array.isArray(trendRes.data) ? trendRes.data : []);
      } catch (e) {
        setError(e?.message || "Failed to load super admin analytics");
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
        title: "Total Users",
        value: summary.totalUsers ?? 0,
        desc: "All registered user accounts",
        icon: Users,
      },
      {
        title: "Total Departments",
        value: summary.totalDepartments ?? 0,
        desc: "Configured departments",
        icon: Building2,
      },
      {
        title: "Total Complaints",
        value: summary.totalComplaints ?? 0,
        desc: "All complaints recorded",
        icon: FileText,
      },
      {
        title: "Overdue Assignments",
        value: summary.overdueAssignments ?? 0,
        desc: "Past scheduled deadline",
        icon: AlertTriangle,
      },
      {
        title: "Escalations",
        value: summary.totalEscalations ?? 0,
        desc: "Recorded escalation events",
        icon: ArrowUpRight,
      },
      {
        title: "AI Flagged",
        value: summary.aiFlaggedComplaints ?? 0,
        desc: "Cases flagged during analysis",
        icon: ShieldCheck,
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
  const complaintDepartmentData = summary?.complaintsByDepartment || [];
  const usersByRoleData = summary?.usersByRole || [];
  const usersByStatusData = summary?.usersByStatus || [];
  const topDepartments = summary?.topDepartments || [];
  const topOfficers = summary?.topOfficers || [];

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Super Admin"
        title="System Analytics"
        description="Operational metrics across users, departments, complaint categories, assignments, and feedback."
        actions={
          <>
            <Button
              type="button"
              variant={months === 6 ? "secondary-blue" : "outline"}
              size="sm"
              onClick={() => setMonths(6)}
            >
              <Clock3 className="h-4 w-4" aria-hidden="true" />
              <span>Last 6 Months</span>
            </Button>
            <Button
              type="button"
              variant={months === 12 ? "secondary-blue" : "outline"}
              size="sm"
              onClick={() => setMonths(12)}
            >
              <BarChart3 className="h-4 w-4" aria-hidden="true" />
              <span>Last 12 Months</span>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => loadData(true)}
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
        <AnalyticsSkeleton />
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load system analytics</AlertTitle>
          <AlertDescription className="mt-1 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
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
              <StatCard
                key={card.title}
                title={card.title}
                value={card.value}
                description={card.desc}
                icon={card.icon}
              />
            ))}
          </div>

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            <StatCard
              title="Citizens"
              value={summary?.totalCitizens ?? 0}
              description="Citizen accounts"
              icon={Users}
            />
            <StatCard
              title="Officers"
              value={summary?.totalOfficers ?? 0}
              description="Officer accounts"
              icon={BadgeCheck}
            />
            <StatCard
              title="Department Admins"
              value={summary?.totalDepartmentAdmins ?? 0}
              description="Department administrators"
              icon={ShieldCheck}
            />
            <StatCard
              title="Avg AI Confidence"
              value={percent(summary?.averageAiConfidence)}
              description="Reported analysis confidence"
              icon={Gauge}
            />
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Complaint Trend"
              description={`Monthly complaint intake (${months} months)`}
            >
              {trend?.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={trend}>
                      <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                      <XAxis
                        dataKey="month"
                        tickMargin={8}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <YAxis
                        allowDecimals={false}
                        tickMargin={8}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <Tooltip contentStyle={tooltipStyle} />
                      <Line
                        type="monotone"
                        dataKey="count"
                        stroke="hsl(var(--chart-1))"
                        strokeWidth={2}
                        dot={{ r: 3 }}
                      />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No trend data"
                  description="No monthly complaint trend data was returned."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaints by Status"
              description="Current complaint lifecycle distribution"
            >
              {complaintStatusData.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={complaintStatusData}
                        dataKey="count"
                        nameKey="name"
                        innerRadius={60}
                        outerRadius={96}
                        paddingAngle={3}
                      >
                        {complaintStatusData.map((entry, index) => (
                          <Cell
                            key={`status-${entry.name}-${index}`}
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
                  title="No status data"
                  description="No status breakdown is currently available."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Complaints by Department"
              description="Volume handled by each department"
            >
              {complaintDepartmentData.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={complaintDepartmentData}>
                      <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                      <XAxis
                        dataKey="name"
                        tickMargin={8}
                        interval={0}
                        height={50}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <YAxis
                        allowDecimals={false}
                        tick={{ fill: "hsl(var(--muted-foreground))", fontSize: 12 }}
                      />
                      <Tooltip contentStyle={tooltipStyle} />
                      <Bar
                        dataKey="count"
                        fill="hsl(var(--chart-2))"
                        radius={[4, 4, 0, 0]}
                      />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              ) : (
                <EmptyState
                  title="No department breakdown"
                  description="No department complaint distribution was returned."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Users by Role"
              description="Account role breakdown across the portal"
            >
              {usersByRoleData.length ? (
                <div className="h-72 w-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <PieChart>
                      <Pie
                        data={usersByRoleData}
                        dataKey="count"
                        nameKey="name"
                        outerRadius={96}
                      >
                        {usersByRoleData.map((entry, index) => (
                          <Cell
                            key={`role-${entry.name}-${index}`}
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
                  title="No user role data"
                  description="User role counts are not currently available."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-3">
            <SectionPanel
              title="Priority Distribution"
              description="Complaint distribution by priority tier"
            >
              {complaintPriorityData.length ? (
                <div className="space-y-3">
                  {complaintPriorityData.map((item) => (
                    <div
                      key={item.name}
                      className="rounded-md border border-border bg-background p-3"
                    >
                      <div className="flex items-center justify-between text-sm">
                        <PriorityBadge priority={item.name} />
                        <span className="font-semibold text-foreground">{item.count}</span>
                      </div>
                      <div className="mt-2 h-1.5 rounded-sm bg-muted">
                        <div
                          className="h-1.5 rounded-sm bg-primary"
                          style={{
                            width: `${Math.min(
                              100,
                              (item.count / (summary?.totalComplaints || 1)) * 100
                            )}%`,
                          }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No priority data"
                  description="Priority counts will appear when complaints exist."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Users by Status"
              description="Account status breakdown"
            >
              {usersByStatusData.length ? (
                <div className="space-y-2.5">
                  {usersByStatusData.map((item) => (
                    <div
                      key={item.name}
                      className="flex items-center justify-between rounded-md border border-border bg-background px-3 py-2.5 text-sm"
                    >
                      <span className="font-medium text-foreground">{item.name}</span>
                      <Badge variant="neutral">{item.count}</Badge>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No user status data"
                  description="Account status breakdown is unavailable."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="AI & Quality Summary"
              description="Automated triage volume and feedback ratings"
            >
              <div className="space-y-3">
                <div className="rounded-md border border-border bg-background p-3">
                  <p className="text-xs text-muted-foreground">AI Analysed Complaints</p>
                  <p className="mt-1 text-xl font-semibold text-foreground">
                    {summary?.aiAnalysedComplaints ?? 0}
                  </p>
                </div>
                <div className="rounded-md border border-border bg-background p-3">
                  <p className="text-xs text-muted-foreground">AI Flagged Complaints</p>
                  <p className="mt-1 text-xl font-semibold text-foreground">
                    {summary?.aiFlaggedComplaints ?? 0}
                  </p>
                </div>
                <div className="rounded-md border border-border bg-background p-3">
                  <p className="text-xs text-muted-foreground">Average Feedback Rating</p>
                  <p className="mt-1 text-xl font-semibold text-foreground">
                    {Number(summary?.averageFeedbackRating ?? 0).toFixed(1)} / 5
                  </p>
                </div>
              </div>
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Top Departments"
              description="Departments with the highest complaint volume"
            >
              {topDepartments.length ? (
                <div className="space-y-3">
                  {topDepartments.map((dept, index) => (
                    <div
                      key={dept.departmentId || dept.departmentName || index}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex items-center justify-between gap-3">
                        <div className="min-w-0">
                          <p className="truncate font-medium text-foreground">
                            {safeText(dept.departmentName || dept.name)}
                          </p>
                          <p className="text-xs text-muted-foreground">
                            ID: {safeText(dept.departmentId)}
                          </p>
                        </div>
                        <Badge variant="info">
                          {dept.complaintCount ?? dept.count ?? 0} complaints
                        </Badge>
                      </div>
                      <div className="mt-2.5 grid grid-cols-2 gap-2 text-xs text-muted-foreground">
                        <div className="rounded-md border border-border bg-surface-subtle/50 px-2.5 py-1.5">
                          Active: {dept.activeComplaints ?? 0}
                        </div>
                        <div className="rounded-md border border-border bg-surface-subtle/50 px-2.5 py-1.5">
                          Resolved: {dept.resolvedComplaints ?? 0}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No top departments"
                  description="Department volume rankings are unavailable."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Top Officers"
              description="Most active officers across departments"
            >
              {topOfficers.length ? (
                <div className="space-y-3">
                  {topOfficers.map((officer, index) => (
                    <div
                      key={officer.officerId || officer.officerName || index}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex items-center justify-between gap-3">
                        <div className="min-w-0">
                          <p className="truncate font-medium text-foreground">
                            {safeText(officer.officerName || officer.name)}
                          </p>
                          <p className="text-xs text-muted-foreground">
                            {safeText(officer.departmentName || officer.department)}
                          </p>
                        </div>
                        <Badge variant="info">
                          {officer.activeAssignments ?? officer.assigned ?? 0} active
                        </Badge>
                      </div>
                      <div className="mt-2.5 grid grid-cols-3 gap-2 text-xs text-muted-foreground">
                        <div className="rounded-md border border-border bg-surface-subtle/50 px-2.5 py-1.5">
                          Completed: {officer.completedAssignments ?? 0}
                        </div>
                        <div className="rounded-md border border-border bg-surface-subtle/50 px-2.5 py-1.5">
                          Overdue: {officer.overdueAssignments ?? 0}
                        </div>
                        <div className="rounded-md border border-border bg-surface-subtle/50 px-2.5 py-1.5">
                          ID: {officer.officerId ?? "-"}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No top officers"
                  description="Officer analytics are not currently available."
                />
              )}
            </SectionPanel>
          </div>

          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Recent Complaints"
              description="Latest complaints recorded across the portal"
            >
              {recentComplaints.length ? (
                <div className="max-h-[420px] space-y-3 overflow-y-auto pr-1">
                  {recentComplaints.map((c, index) => (
                    <div
                      key={c.complaintId || index}
                      className="rounded-md border border-border bg-background p-3.5"
                    >
                      <div className="flex flex-wrap items-start justify-between gap-3">
                        <div className="min-w-0">
                          <p className="font-medium text-foreground">
                            {safeText(c.title)}
                          </p>
                          <p className="mt-1 text-xs text-muted-foreground">
                            {safeText(c.complaintId)} | {safeText(c.department)}
                          </p>
                        </div>
                        <div className="flex flex-wrap items-center gap-2">
                          <StatusBadge status={c.status} />
                          <PriorityBadge priority={c.priority} />
                          {c.complaintId ? (
                            <Button asChild variant="outline" size="sm">
                              <Link to={`/super-admin/complaints/${c.complaintId}`}>
                                Inspect
                              </Link>
                            </Button>
                          ) : null}
                        </div>
                      </div>
                      <div className="mt-2.5 flex flex-wrap gap-x-4 gap-y-1 text-xs text-muted-foreground">
                        <span>
                          Category:{" "}
                          {c.category ? (
                            <CategoryLabel category={c.category} />
                          ) : (
                            "-"
                          )}
                        </span>
                        <span>Assignment: {safeText(c.assignmentStatus)}</span>
                        <span>Citizen: {safeText(c.citizenName)}</span>
                        <span>Officer: {safeText(c.officerName)}</span>
                        <span>Created: {c.createdAt ? formatDate(c.createdAt) : "-"}</span>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No recent complaints"
                  description="No recent complaint records were returned."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaint Mix"
              description="Category, department, and service summary counts"
            >
              <div className="space-y-4">
                <div>
                  <p className="mb-2 text-xs font-medium uppercase tracking-wide text-muted-foreground">
                    Category Snapshot
                  </p>
                  <div className="flex flex-wrap gap-2">
                    {complaintCategoryData.map((item) => (
                      <Badge key={item.name} variant="neutral">
                        {item.displayName}: {item.count}
                      </Badge>
                    ))}
                    {!complaintCategoryData.length ? (
                      <span className="text-sm text-muted-foreground">No data</span>
                    ) : null}
                  </div>
                </div>

                <div>
                  <p className="mb-2 text-xs font-medium uppercase tracking-wide text-muted-foreground">
                    Department Snapshot
                  </p>
                  <div className="flex flex-wrap gap-2">
                    {complaintDepartmentData.map((item) => (
                      <Badge key={item.name} variant="neutral">
                        {item.name}: {item.count}
                      </Badge>
                    ))}
                    {!complaintDepartmentData.length ? (
                      <span className="text-sm text-muted-foreground">No data</span>
                    ) : null}
                  </div>
                </div>

                <div className="grid grid-cols-2 gap-3 pt-1">
                  <div className="rounded-md border border-border bg-background p-3">
                    <p className="text-xs text-muted-foreground">Total Feedbacks</p>
                    <p className="mt-1 text-lg font-semibold text-foreground">
                      {summary?.totalFeedbacks ?? 0}
                    </p>
                  </div>
                  <div className="rounded-md border border-border bg-background p-3">
                    <p className="text-xs text-muted-foreground">Unassigned</p>
                    <p className="mt-1 text-lg font-semibold text-foreground">
                      {summary?.unassignedComplaints ?? 0}
                    </p>
                  </div>
                </div>
              </div>
            </SectionPanel>
          </div>
        </>
      )}
    </div>
  );
}
