import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertCircle,
  AlertTriangle,
  ArrowUpRight,
  BadgeCheck,
  BarChart3,
  CheckCircle2,
  ClipboardList,
  Clock3,
  FilePlus2,
  FileText,
  RefreshCw,
  Star,
  ThumbsDown,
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

export default function CitizenDashboard() {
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
          api.get("/citizen/dashboard/summary"),
          api.get("/citizen/dashboard/recent-complaints"),
          api.get("/citizen/dashboard/trend", { params: { months } }),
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
            "Failed to load citizen dashboard data."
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
        desc: "All complaints submitted by you",
        icon: FileText,
      },
      {
        title: "Pending Complaints",
        value: summary.pendingComplaints ?? 0,
        desc: "Awaiting department review",
        icon: AlertTriangle,
      },
      {
        title: "In Progress",
        value: summary.inProgressComplaints ?? 0,
        desc: "Currently being processed",
        icon: ArrowUpRight,
      },
      {
        title: "Resolved",
        value: summary.resolvedComplaints ?? 0,
        desc: "Closed as resolved",
        icon: CheckCircle2,
      },
      {
        title: "Rejected",
        value: summary.rejectedComplaints ?? 0,
        desc: "Closed as rejected",
        icon: ThumbsDown,
      },
      {
        title: "High Priority",
        value: summary.highPriorityComplaints ?? 0,
        desc: "Marked high priority",
        icon: BadgeCheck,
      },
    ];
  }, [summary]);

  const statusData = summary?.complaintsByStatus || [];
  const categoryData = useMemo(
    () =>
      (summary?.complaintsByCategory || []).map((item) => ({
        ...item,
        displayName: getCategoryLabel(item.name),
      })),
    [summary]
  );
  const priorityData = summary?.complaintsByPriority || [];
  const monthlyTrend = trend?.length ? trend : summary?.monthlyTrend || [];

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Citizen Portal"
        title="Citizen Dashboard"
        description="Monitor your submitted grievances, status distribution, monthly trend, and recent updates."
        actions={
          <>
            <Button asChild size="sm">
              <Link to="/complaint">
                <FilePlus2 className="h-4 w-4" aria-hidden="true" />
                <span>File Complaint</span>
              </Link>
            </Button>
            <Button asChild variant="outline" size="sm">
              <Link to="/citizen/my-complaints">
                <ClipboardList className="h-4 w-4" aria-hidden="true" />
                <span>My Complaints</span>
              </Link>
            </Button>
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
          <AlertTitle>Unable to load dashboard</AlertTitle>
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
          {/* Primary KPIs */}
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

          {/* Feedback & Activity KPIs */}
          <div className="grid gap-4 sm:grid-cols-3">
            <StatCard
              title="Average Feedback"
              value={`${Number(summary?.averageFeedbackRating ?? 0).toFixed(1)} / 5`}
              description="Submitted satisfaction rating"
              icon={Star}
            />
            <StatCard
              title="Feedback Entries"
              value={summary?.feedbackCount ?? 0}
              description="Total feedback responses"
              icon={Users}
            />
            <StatCard
              title="Last Complaint"
              value={
                summary?.lastComplaintAt
                  ? formatDate(summary.lastComplaintAt)
                  : "-"
              }
              description="Most recent complaint date"
              icon={FileText}
            />
          </div>

          {/* Trend & Status Breakdown */}
          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Monthly Complaint Trend"
              description={`Complaint volume over the last ${months} months`}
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
                        tickMargin={8}
                        tick={{ fontSize: 12, fill: "hsl(var(--muted-foreground))" }}
                        stroke="hsl(var(--border))"
                      />
                      <YAxis
                        allowDecimals={false}
                        tickMargin={8}
                        tick={{ fontSize: 12, fill: "hsl(var(--muted-foreground))" }}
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
                  description="No complaint activity was recorded in the selected period."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Complaints by Status"
              description="Distribution across complaint lifecycle states"
            >
              {statusData.length ? (
                <div className="space-y-4">
                  <div className="h-[230px] w-full">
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
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                  <div className="flex flex-wrap gap-2 border-t border-border pt-3">
                    {statusData.map((entry) => (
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
                  description="Submit a complaint to view status statistics."
                />
              )}
            </SectionPanel>
          </div>

          {/* Category & Priority */}
          <div className="grid gap-6 xl:grid-cols-2">
            <SectionPanel
              title="Complaints by Category"
              description="Breakdown across service categories"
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
                        tickMargin={8}
                        interval={0}
                        height={52}
                        tick={{ fontSize: 11, fill: "hsl(var(--muted-foreground))" }}
                        stroke="hsl(var(--border))"
                      />
                      <YAxis
                        allowDecimals={false}
                        tick={{ fontSize: 12, fill: "hsl(var(--muted-foreground))" }}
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
                  description="Category statistics will appear once complaints are registered."
                />
              )}
            </SectionPanel>

            <SectionPanel
              title="Priority Breakdown"
              description="Assigned priority distribution for your complaints"
            >
              {priorityData.length ? (
                <div className="space-y-3">
                  {priorityData.map((item) => {
                    const count = Number(item.count || 0);
                    const total = Number(summary?.totalComplaints || 1);
                    const percent = Math.min(100, (count / total) * 100);

                    return (
                      <div
                        key={item.name}
                        className="rounded-md border border-border bg-surface-subtle/50 p-3"
                      >
                        <div className="flex items-center justify-between gap-2 text-sm">
                          <PriorityBadge priority={item.name} />
                          <span className="font-semibold text-foreground">
                            {safeText(item.count, 0)}
                          </span>
                        </div>
                        <div className="mt-2 h-2 w-full overflow-hidden rounded-sm bg-muted">
                          <div
                            className="h-full bg-primary"
                            style={{ width: `${percent}%` }}
                          />
                        </div>
                      </div>
                    );
                  })}

                  <div className="grid grid-cols-3 gap-2 border-t border-border pt-3 text-center text-xs">
                    <div className="rounded-md border border-border bg-background p-2.5">
                      <p className="text-muted-foreground">High</p>
                      <p className="mt-0.5 text-sm font-semibold text-foreground">
                        {summary?.highPriorityComplaints ?? 0}
                      </p>
                    </div>
                    <div className="rounded-md border border-border bg-background p-2.5">
                      <p className="text-muted-foreground">Medium</p>
                      <p className="mt-0.5 text-sm font-semibold text-foreground">
                        {summary?.mediumPriorityComplaints ?? 0}
                      </p>
                    </div>
                    <div className="rounded-md border border-border bg-background p-2.5">
                      <p className="text-muted-foreground">Low</p>
                      <p className="mt-0.5 text-sm font-semibold text-foreground">
                        {summary?.lowPriorityComplaints ?? 0}
                      </p>
                    </div>
                  </div>
                </div>
              ) : (
                <EmptyState
                  title="No priority data"
                  description="Priority counts will appear once complaints are registered."
                />
              )}
            </SectionPanel>
          </div>

          {/* Recent Complaints */}
          <SectionPanel
            title="Recent Complaints"
            description="Latest complaints submitted under your account"
            actions={
              <Button asChild variant="outline" size="sm">
                <Link to="/citizen/my-complaints">View All Complaints</Link>
              </Button>
            }
          >
            {recentComplaints.length ? (
              <>
                {/* Desktop Table */}
                <div className="hidden md:block">
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Complaint ID</TableHead>
                        <TableHead>Title &amp; Category</TableHead>
                        <TableHead>Status</TableHead>
                        <TableHead>Priority</TableHead>
                        <TableHead>Officer</TableHead>
                        <TableHead>Created</TableHead>
                        <TableHead className="text-right">Actions</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {recentComplaints.map((c, index) => (
                        <TableRow key={c.complaintId || index}>
                          <TableCell className="font-mono text-xs font-medium">
                            {safeText(c.complaintId)}
                          </TableCell>
                          <TableCell>
                            <p className="font-medium text-foreground">
                              {safeText(c.title)}
                            </p>
                            <p className="text-xs text-muted-foreground">
                              <CategoryLabel category={c.category} />
                            </p>
                          </TableCell>
                          <TableCell>
                            <StatusBadge status={c.status} />
                          </TableCell>
                          <TableCell>
                            <PriorityBadge priority={c.priority} />
                          </TableCell>
                          <TableCell className="text-sm text-muted-foreground">
                            {safeText(c.officerName, "Unassigned")}
                          </TableCell>
                          <TableCell className="whitespace-nowrap text-xs text-muted-foreground">
                            {c.createdAt ? formatDate(c.createdAt) : "-"}
                          </TableCell>
                          <TableCell className="text-right">
                            <div className="inline-flex items-center gap-1.5">
                              <Button asChild variant="outline" size="sm">
                                <Link to={`/citizen/complaints/${c.complaintId}`}>
                                  Details
                                </Link>
                              </Button>
                              <Button asChild variant="ghost" size="sm">
                                <Link
                                  to={`/citizen/complaints/${c.complaintId}/track`}
                                >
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

                {/* Mobile Cards */}
                <div className="space-y-3 md:hidden">
                  {recentComplaints.map((c, index) => (
                    <div
                      key={c.complaintId || index}
                      className="rounded-md border border-border bg-background p-4"
                    >
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <span className="font-mono text-xs font-semibold text-muted-foreground">
                          {safeText(c.complaintId)}
                        </span>
                        <StatusBadge status={c.status} />
                      </div>
                      <h3 className="mt-2 text-sm font-semibold text-foreground">
                        {safeText(c.title)}
                      </h3>
                      <div className="mt-2 flex flex-wrap items-center gap-2 text-xs text-muted-foreground">
                        <CategoryLabel category={c.category} asBadge />
                        <PriorityBadge priority={c.priority} />
                      </div>
                      <p className="mt-2 text-xs text-muted-foreground">
                        Officer: {safeText(c.officerName, "Unassigned")} •{" "}
                        {c.createdAt ? formatDate(c.createdAt) : "-"}
                      </p>
                      <div className="mt-3 flex gap-2">
                        <Button
                          asChild
                          variant="outline"
                          size="sm"
                          className="flex-1"
                        >
                          <Link to={`/citizen/complaints/${c.complaintId}`}>
                            Details
                          </Link>
                        </Button>
                        <Button
                          asChild
                          variant="secondary"
                          size="sm"
                          className="flex-1"
                        >
                          <Link to={`/citizen/complaints/${c.complaintId}/track`}>
                            Track
                          </Link>
                        </Button>
                      </div>
                    </div>
                  ))}
                </div>
              </>
            ) : (
              <EmptyState
                title="No recent complaints"
                description="You have not registered any complaints yet."
                action={
                  <Button asChild size="sm">
                    <Link to="/complaint">Register First Complaint</Link>
                  </Button>
                }
              />
            )}
          </SectionPanel>
        </>
      )}
    </div>
  );
}
