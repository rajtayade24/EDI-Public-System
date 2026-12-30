import React, { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import {
  AlertCircle,
  ArrowLeft,
  Clock3,
  FileText,
  GitBranch,
  Image as ImageIcon,
  RefreshCcw,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import {
  EmptyState,
  PageHeading,
  SectionPanel,
  StatusBadge,
} from "@/components/common";
import { getComplaintTrackingDetails } from "@/services/complaintService";

function formatDateTime(value) {
  if (!value) return "—";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "—";
  return new Intl.DateTimeFormat("en-IN", {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(date);
}

export default function TrackComplaint() {
  const { complaintId } = useParams();
  const [tracking, setTracking] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState("");

  const fetchTracking = useCallback(
    async (isRefresh = false) => {
      if (!complaintId) return;
      try {
        if (isRefresh) setRefreshing(true);
        else setLoading(true);
        setError("");

        const data = await getComplaintTrackingDetails(complaintId);
        setTracking(data || null);
      } catch (err) {
        setError(
          err?.response?.data?.message ||
            err?.message ||
            "Failed to load complaint tracking details."
        );
      } finally {
        setLoading(false);
        setRefreshing(false);
      }
    },
    [complaintId]
  );

  useEffect(() => {
    fetchTracking(false);
  }, [fetchTracking]);

  const header = (
    <PageHeading
      sectionLabel={`Tracking • #${complaintId}`}
      title="Complaint Status Tracking"
      description="Chronological tracking updates recorded for your complaint."
      actions={
        <>
          <Button asChild variant="outline" size="sm">
            <Link to="/citizen/my-complaints">
              <ArrowLeft className="h-4 w-4" aria-hidden="true" />
              <span>My Complaints</span>
            </Link>
          </Button>
          <Button asChild variant="outline" size="sm">
            <Link to={`/citizen/complaints/${complaintId}`}>
              <FileText className="h-4 w-4" aria-hidden="true" />
              <span>View Details</span>
            </Link>
          </Button>
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => fetchTracking(true)}
            disabled={loading || refreshing}
          >
            <RefreshCcw
              className={`h-4 w-4 ${refreshing ? "animate-spin" : ""}`}
              aria-hidden="true"
            />
            <span>Refresh</span>
          </Button>
        </>
      }
    />
  );

  if (loading) {
    return (
      <div className="space-y-6">
        {header}
        <Skeleton className="h-44 w-full" />
        <Skeleton className="h-56 w-full" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {header}

      {error ? (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load tracking</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => fetchTracking(false)}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      ) : null}

      {!error && !tracking ? (
        <EmptyState
          title="No tracking data found"
          description="Tracking records are not available for this complaint."
        />
      ) : null}

      {tracking ? (
        <>
          <SectionPanel
            title="Current Status"
            icon={Clock3}
            actions={
              tracking.currentStatus ? (
                <StatusBadge status={tracking.currentStatus} />
              ) : null
            }
          >
            {tracking.statusHistory ? (
              <div className="space-y-4">
                <p className="text-xs text-muted-foreground">
                  Last Updated:{" "}
                  <span className="font-medium text-foreground">
                    {formatDateTime(tracking.statusHistory.updatedAt)}
                  </span>
                </p>

                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-2 rounded-md border border-border bg-surface-subtle/50 p-4">
                    <div className="flex items-center gap-2 text-sm font-semibold text-foreground">
                      <FileText className="h-4 w-4 text-primary" aria-hidden="true" />
                      <span>Latest Remarks</span>
                    </div>
                    <p className="whitespace-pre-wrap text-sm leading-6 text-foreground">
                      {tracking.statusHistory.remarks || "No remarks provided."}
                    </p>
                    <p className="text-xs text-muted-foreground">
                      Updated by:{" "}
                      {tracking.statusHistory.updatedBy || "System"}
                    </p>
                  </div>

                  <div className="space-y-2 rounded-md border border-border bg-surface-subtle/50 p-4">
                    <div className="flex items-center gap-2 text-sm font-semibold text-foreground">
                      <ImageIcon className="h-4 w-4 text-primary" aria-hidden="true" />
                      <span>Status Proof Image</span>
                    </div>
                    {tracking.statusHistory.imageUrl ? (
                      <a
                        href={tracking.statusHistory.imageUrl}
                        target="_blank"
                        rel="noreferrer"
                        className="block overflow-hidden rounded-md border border-border bg-card"
                      >
                        <img
                          src={tracking.statusHistory.imageUrl}
                          alt="Latest status proof"
                          className="h-52 w-full object-cover"
                        />
                      </a>
                    ) : (
                      <p className="text-sm text-muted-foreground">
                        No image uploaded for this status update.
                      </p>
                    )}
                  </div>
                </div>
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">
                No status updates recorded yet.
              </p>
            )}
          </SectionPanel>

          <SectionPanel
            title="Status Timeline"
            description="Recorded milestones and remarks in chronological order"
            icon={GitBranch}
          >
            {tracking.history && tracking.history.length > 0 ? (
              <ol className="space-y-4 border-l-2 border-border pl-5">
                {tracking.history.map((item, index) => (
                  <li
                    key={`${item.updatedAt || "entry"}-${index}`}
                    className="relative"
                  >
                    <span
                      className="absolute -left-[27px] top-4 h-3 w-3 rounded-full border-2 border-card bg-primary"
                      aria-hidden="true"
                    />
                    <div className="space-y-2.5 rounded-md border border-border bg-background p-4">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <StatusBadge status={item.status} />
                        <span className="text-xs text-muted-foreground">
                          {formatDateTime(item.updatedAt)}
                        </span>
                      </div>

                      <p className="whitespace-pre-wrap text-sm leading-6 text-foreground">
                        {item.remarks || "No remarks provided."}
                      </p>

                      <div className="flex flex-wrap items-center justify-between gap-3 border-t border-border pt-2 text-xs text-muted-foreground">
                        <span>Updated by: {item.updatedBy || "System"}</span>
                        {item.imageUrl ? (
                          <a
                            href={item.imageUrl}
                            target="_blank"
                            rel="noreferrer"
                            className="font-medium text-primary underline-offset-4 hover:underline"
                          >
                            View image proof
                          </a>
                        ) : (
                          <span>No image attached</span>
                        )}
                      </div>
                    </div>
                  </li>
                ))}
              </ol>
            ) : (
              <EmptyState
                title="No tracking history available"
                description="Status timeline entries will appear here as staff process this complaint."
              />
            )}
          </SectionPanel>
        </>
      ) : null}
    </div>
  );
}
