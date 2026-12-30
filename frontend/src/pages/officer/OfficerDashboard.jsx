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
  FileText,
  RefreshCw,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import StatCard from "@/components/StatCard";
import { PageHeading, SectionPanel } from "@/components/common";
import { api } from "@/services/api";
import AssignedComplaints from "./AssignedComplaints";

export default function OfficerDashboard() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const loadSummary = useCallback(async (refresh = false) => {
    try {
      setError("");
      if (refresh) setRefreshing(true);
      else setLoading(true);

      const res = await api.get("/officer/dashboard/summary");
      setSummary(res.data || null);
    } catch (err) {
      console.error(err);
      setError(
        err?.response?.data?.message ||
          err?.message ||
          "Failed to load officer dashboard summary."
      );
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    loadSummary(false);
  }, [loadSummary]);

  const primaryStats = useMemo(
    () => [
      {
        title: "Assigned Complaints",
        value: summary?.totalAssigned ?? 0,
        description: "Total cases assigned to you",
        icon: ClipboardList,
      },
      {
        title: "High Priority",
        value: summary?.highPriorityComplaints ?? 0,
        description: "Marked high urgency",
        icon: AlertTriangle,
      },
      {
        title: "Due Today",
        value: summary?.dueTodayAssignments ?? 0,
        description: "Assignments due today",
        icon: Clock3,
      },
      {
        title: "Completed Assignments",
        value: summary?.completedAssignments ?? 0,
        description: "Resolved and closed",
        icon: CheckCircle2,
      },
    ],
    [summary]
  );

  const secondaryStats = useMemo(
    () => [
      {
        title: "Accepted Assignments",
        value: summary?.acceptedAssignments ?? 0,
        description: "Accepted workload",
        icon: BadgeCheck,
      },
      {
        title: "Active Assignments",
        value: summary?.activeAssignments ?? 0,
        description: "Currently in progress",
        icon: ArrowUpRight,
      },
      {
        title: "Rejected Assignments",
        value: summary?.rejectedAssignments ?? 0,
        description: "Declined or reassigned",
        icon: AlertTriangle,
      },
      {
        title: "Feedback Count",
        value: summary?.feedbackCount ?? 0,
        description: "Citizen feedback entries",
        icon: FileText,
      },
    ],
    [summary]
  );

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel="Officer Portal"
        title="Officer Dashboard"
        description="Monitor assigned complaints, priority cases, due workload, and assignment progress."
        actions={
          <>
            <Button asChild variant="outline" size="sm">
              <Link to="/officer/assigned">
                <ClipboardList className="h-4 w-4" aria-hidden="true" />
                <span>Assigned Queue</span>
              </Link>
            </Button>
            <Button asChild variant="outline" size="sm">
              <Link to="/officer/analytics">
                <BarChart3 className="h-4 w-4" aria-hidden="true" />
                <span>Analytics</span>
              </Link>
            </Button>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => loadSummary(true)}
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
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-24 w-full" />
          ))}
        </div>
      ) : error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load officer summary</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => loadSummary(false)}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      ) : (
        <div className="space-y-4">
          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            {primaryStats.map((item) => (
              <StatCard key={item.title} {...item} />
            ))}
          </div>

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
            {secondaryStats.map((item) => (
              <StatCard key={item.title} {...item} />
            ))}
          </div>
        </div>
      )}

      <SectionPanel
        title="Assigned Complaints Queue"
        description="Search, filter, and open complaints assigned to your account."
      >
        <AssignedComplaints embedded />
      </SectionPanel>
    </div>
  );
}
