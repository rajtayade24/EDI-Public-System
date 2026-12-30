import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  AlertCircle,
  ArrowLeft,
  CalendarDays,
  CheckCircle2,
  Clock3,
  Compass,
  Download,
  FileText,
  GitBranch,
  ImageIcon,
  Landmark,
  MapPin,
  Paperclip,
  ShieldAlert,
  ThermometerSun,
  Trash2,
  User,
  UserCog,
  Users,
} from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Separator } from "@/components/ui/separator";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import {
  CategoryLabel,
  EmptyState,
  PageHeading,
  PriorityBadge,
  SectionPanel,
  StatusBadge,
} from "@/components/common";
import { formatDate } from "@/utils/formatDate";
import { getComplaintByIdForRole } from "@/services/roleApisService";
import { deleteComplaintByComplaintId } from "@/services/complaintService";
import { downloadComplaintPdf } from "@/services/reportService";
import useAuthStore from "@/store/useAuthStore";
import { toast } from "sonner";

function toArray(value) {
  if (!value) return [];
  return Array.isArray(value) ? value : [value];
}

function formatFullName(person) {
  if (!person) return null;
  return [person.firstName, person.middleName, person.lastName]
    .filter(Boolean)
    .join(" ");
}

function safeDate(value) {
  return value ? formatDate(value) : "—";
}

function FieldRow({ label, value }) {
  return (
    <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
      <span className="block text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
        {label}
      </span>
      <span className="mt-1 block break-words text-sm font-medium text-foreground">
        {value ?? "—"}
      </span>
    </div>
  );
}

function PersonCard({ title, person, fallback = "—" }) {
  const name = formatFullName(person);

  return (
    <SectionPanel title={title} icon={User}>
      <div className="grid gap-3">
        <FieldRow label="Name" value={name || fallback} />
        <FieldRow label="Email" value={person?.email} />
        <FieldRow label="Mobile" value={person?.mobile} />
        <FieldRow label="Role" value={person?.role} />
      </div>
    </SectionPanel>
  );
}

function TimelineItem({ item }) {
  const statusVal = item?.status ?? item?.level;

  return (
    <div className="rounded-md border border-border bg-surface-subtle/40 p-3.5">
      <div className="flex flex-wrap items-center justify-between gap-2">
        {statusVal ? (
          <StatusBadge status={statusVal} />
        ) : (
          <Badge variant="outline">Update</Badge>
        )}
        <span className="text-xs text-muted-foreground">
          {safeDate(item?.updatedAt ?? item?.createdAt ?? item?.transferredAt)}
        </span>
      </div>

      {item?.remarks ? (
        <p className="mt-2.5 text-sm leading-6 text-foreground">
          {item.remarks}
        </p>
      ) : null}
      {item?.reason ? (
        <p className="mt-2.5 text-sm leading-6 text-foreground">
          {item.reason}
        </p>
      ) : null}

      <div className="mt-3 grid gap-2.5 sm:grid-cols-2">
        {item?.updatedBy ? (
          <FieldRow
            label="Updated By"
            value={
              typeof item.updatedBy === "string"
                ? item.updatedBy
                : formatFullName(item.updatedBy)
            }
          />
        ) : null}
        {item?.updatedBy?.role ? (
          <FieldRow label="Role" value={item.updatedBy.role} />
        ) : null}
        {item?.imageUrl ? (
          <div className="rounded-md border border-border bg-card p-3 sm:col-span-2">
            <span className="block text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
              Attachment
            </span>
            <a
              href={item.imageUrl}
              target="_blank"
              rel="noreferrer"
              className="mt-1 inline-block break-all text-xs font-medium text-primary underline-offset-4 hover:underline"
            >
              View attachment
            </a>
          </div>
        ) : null}
      </div>
    </div>
  );
}

export default function ComplaintDetails() {
  const { complaintId } = useParams();
  const userRole = (useAuthStore((s) => s.user?.role) || "").toUpperCase();

  const [complaint, setComplaint] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [deleting, setDeleting] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const [confirmDeleteOpen, setConfirmDeleteOpen] = useState(false);

  const navigate = useNavigate();

  const isCitizen = userRole === "CITIZEN";
  const isOfficer = userRole === "OFFICER";
  const isDepartmentAdmin = userRole === "DEPARTMENT_ADMIN";
  const isSuperAdmin = userRole === "SUPER_ADMIN";

  const canSeeAIAnalysis = isOfficer || isDepartmentAdmin || isSuperAdmin;
  const canSeeRouting = isOfficer || isDepartmentAdmin || isSuperAdmin;
  const canSeeCitizenDetails = isOfficer || isDepartmentAdmin || isSuperAdmin;
  const canSeeOfficerDetails = isDepartmentAdmin || isSuperAdmin;
  const canSeeFraudSignals = isDepartmentAdmin || isSuperAdmin;
  const canSeeGeoDetails = true;

  const roleLabel = useMemo(() => {
    if (isCitizen) return "Citizen View";
    if (isOfficer) return "Officer View";
    if (isDepartmentAdmin) return "Department Admin View";
    if (isSuperAdmin) return "Super Admin View";
    return "Complaint View";
  }, [isCitizen, isOfficer, isDepartmentAdmin, isSuperAdmin]);

  const normalizedComplaint = useMemo(() => {
    if (!complaint) return null;

    const departmentName =
      complaint?.department?.name ??
      complaint?.departmentName ??
      complaint?.department ??
      "—";

    const imageUrl =
      complaint?.imageUrl ??
      complaint?.complaintFiles?.[0]?.url ??
      complaint?.complaintFiles?.[0]?.fileUrl ??
      null;

    return {
      ...complaint,
      departmentName,
      imageUrl,
      statusHistoryItems: toArray(complaint?.statusHistory),
      transferHistoryItems: toArray(complaint?.transferHistory),
      assignmentsItems: toArray(complaint?.assignments),
      ai: complaint?.aiAnalysis ?? complaint?.aiResponse ?? null,
    };
  }, [complaint]);

  const fetchComplaint = useCallback(async () => {
    if (!complaintId || !userRole) return;
    try {
      setLoading(true);
      setError("");
      const c = await getComplaintByIdForRole(complaintId, userRole);
      setComplaint(c);
    } catch (err) {
      const msg =
        typeof err === "string"
          ? err
          : err?.message || "Failed to load complaint details.";
      setError(msg);
      toast.error(msg);
    } finally {
      setLoading(false);
    }
  }, [complaintId, userRole]);

  useEffect(() => {
    fetchComplaint();
  }, [fetchComplaint]);

  const handleDownloadPdf = async () => {
    try {
      setDownloading(true);
      await downloadComplaintPdf(complaintId);
      toast.success("Complaint report download started.");
    } catch (err) {
      toast.error(err?.message || "Failed to download complaint report.");
    } finally {
      setDownloading(false);
    }
  };

  const canDelete =
    isCitizen &&
    ["PENDING", "IN_PROGRESS"].includes(normalizedComplaint?.status);

  const handleDeleteConfirm = async () => {
    if (!canDelete) {
      toast.error(
        "Complaint can only be deleted when status is PENDING or IN_PROGRESS."
      );
      setConfirmDeleteOpen(false);
      return;
    }

    try {
      setDeleting(true);
      await deleteComplaintByComplaintId(normalizedComplaint.complaintId);
      toast.success("Complaint deleted successfully.");
      setConfirmDeleteOpen(false);
      navigate("/citizen/my-complaints");
    } catch (err) {
      toast.error(
        err?.response?.data?.message ||
          err?.message ||
          "Failed to delete complaint."
      );
    } finally {
      setDeleting(false);
    }
  };

  const backTarget = useMemo(() => {
    if (isOfficer) {
      return { to: "/officer/assigned", label: "Assigned Complaints" };
    }
    if (isDepartmentAdmin) {
      return { to: "/admin/complaints", label: "Department Complaints" };
    }
    if (isSuperAdmin) {
      return { to: "/super-admin/complaints", label: "All Complaints" };
    }
    return { to: "/citizen/my-complaints", label: "My Complaints" };
  }, [isOfficer, isDepartmentAdmin, isSuperAdmin]);

  if (loading) {
    return (
      <div className="space-y-6">
        <PageHeading
          sectionLabel={`${roleLabel} • #${complaintId}`}
          title="Complaint Details"
          description="Loading complaint record and status history..."
          actions={
            <Button asChild variant="outline" size="sm">
              <Link to={backTarget.to}>
                <ArrowLeft className="h-4 w-4" aria-hidden="true" />
                <span>{backTarget.label}</span>
              </Link>
            </Button>
          }
        />
        <div className="grid gap-6 lg:grid-cols-3">
          <Skeleton className="h-80 w-full lg:col-span-2" />
          <Skeleton className="h-80 w-full" />
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="space-y-6">
        <PageHeading
          sectionLabel={`${roleLabel} • #${complaintId}`}
          title="Complaint Details"
          description="Complaint record could not be retrieved."
        />
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load complaint</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error}</span>
            <div className="flex gap-2">
              <Button type="button" variant="outline" size="sm" onClick={fetchComplaint}>
                Retry
              </Button>
              <Button asChild variant="outline" size="sm">
                <Link to={backTarget.to}>{backTarget.label}</Link>
              </Button>
            </div>
          </AlertDescription>
        </Alert>
      </div>
    );
  }

  if (!normalizedComplaint) {
    return (
      <div className="space-y-6">
        <PageHeading
          sectionLabel={`${roleLabel} • #${complaintId}`}
          title="Complaint Details"
          description="No matching complaint record was found."
        />
        <EmptyState
          title="No complaint found"
          description="The requested complaint record could not be loaded for your role."
          action={
            <Button asChild variant="outline" size="sm">
              <Link to={backTarget.to}>{backTarget.label}</Link>
            </Button>
          }
        />
      </div>
    );
  }

  const ai = normalizedComplaint.ai;
  const mapUrl =
    normalizedComplaint?.latitude != null &&
    normalizedComplaint?.longitude != null
      ? `https://www.google.com/maps?q=${normalizedComplaint.latitude},${normalizedComplaint.longitude}`
      : null;

  const trackUrl = normalizedComplaint?.complaintId
    ? `/citizen/complaints/${normalizedComplaint.complaintId}/track`
    : `/citizen/complaints/${complaintId}/track`;

  return (
    <div className="space-y-6">
      <PageHeading
        sectionLabel={`${roleLabel} • #${normalizedComplaint.complaintId}`}
        title={normalizedComplaint.title || "Complaint Details"}
        description={
          isCitizen
            ? "Review your submitted complaint record, status updates, and supporting metadata."
            : "Review the complete complaint record, routing, and history."
        }
        actions={
          <>
            <Button asChild variant="outline" size="sm">
              <Link to={backTarget.to}>
                <ArrowLeft className="h-4 w-4" aria-hidden="true" />
                <span>{backTarget.label}</span>
              </Link>
            </Button>

            {isCitizen && (
              <Button asChild variant="secondary-blue" size="sm">
                <Link to={trackUrl}>
                  <GitBranch className="h-4 w-4" aria-hidden="true" />
                  <span>Track Status</span>
                </Link>
              </Button>
            )}

            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={handleDownloadPdf}
              disabled={downloading}
            >
              <Download className="h-4 w-4" aria-hidden="true" />
              <span>{downloading ? "Downloading..." : "Download PDF"}</span>
            </Button>

            {isCitizen && (
              <Button
                type="button"
                variant="destructive"
                size="sm"
                disabled={deleting || !canDelete}
                onClick={() => setConfirmDeleteOpen(true)}
              >
                <Trash2 className="h-4 w-4" aria-hidden="true" />
                <span>{deleting ? "Deleting..." : "Delete"}</span>
              </Button>
            )}
          </>
        }
      />

      {/* Status & Key Dates Strip */}
      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <div className="rounded-md border border-border bg-surface-subtle/60 p-3.5">
          <span className="block text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            Current Status
          </span>
          <div className="mt-1.5">
            <StatusBadge status={normalizedComplaint.status} />
          </div>
        </div>

        <div className="rounded-md border border-border bg-surface-subtle/60 p-3.5">
          <span className="block text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            Priority
          </span>
          <div className="mt-1.5">
            <PriorityBadge priority={normalizedComplaint.priority} />
          </div>
        </div>

        <div className="rounded-md border border-border bg-surface-subtle/60 p-3.5">
          <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            <CalendarDays className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Submitted</span>
          </div>
          <p className="mt-1.5 text-sm font-medium text-foreground">
            {safeDate(normalizedComplaint.createdAt)}
          </p>
        </div>

        <div className="rounded-md border border-border bg-surface-subtle/60 p-3.5">
          <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-muted-foreground">
            <Clock3 className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Due By</span>
          </div>
          <p className="mt-1.5 text-sm font-medium text-foreground">
            {safeDate(normalizedComplaint.dueAt)}
          </p>
        </div>
      </div>

      {isCitizen && !canDelete ? (
        <p className="text-xs text-muted-foreground">
          Note: Deletion is only permitted while a complaint is in{" "}
          <strong className="text-foreground">Pending</strong> or{" "}
          <strong className="text-foreground">In Progress</strong> status.
        </p>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <div className="space-y-6 lg:col-span-2">
          <SectionPanel title="Complaint Information" icon={FileText}>
            <div className="space-y-4">
              <div>
                <p className="text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                  Description
                </p>
                <p className="mt-1.5 whitespace-pre-wrap text-sm leading-6 text-foreground">
                  {normalizedComplaint.description || "No description provided."}
                </p>
              </div>

              <Separator />

              <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
                <FieldRow
                  label="Complaint ID"
                  value={normalizedComplaint.complaintId}
                />
                {normalizedComplaint.id != null && (
                  <FieldRow label="Record ID" value={normalizedComplaint.id} />
                )}
                <FieldRow
                  label="Category"
                  value={<CategoryLabel category={normalizedComplaint.category} />}
                />
                <FieldRow
                  label="Department"
                  value={normalizedComplaint.departmentName}
                />
                <FieldRow
                  label="Overdue"
                  value={normalizedComplaint.overdue ? "Yes" : "No"}
                />

                {canSeeGeoDetails && (
                  <>
                    <FieldRow
                      label="Location Hint"
                      value={normalizedComplaint.locationHint ?? "—"}
                    />
                    <FieldRow
                      label="Coordinates"
                      value={
                        normalizedComplaint.latitude != null &&
                        normalizedComplaint.longitude != null
                          ? `${normalizedComplaint.latitude}, ${normalizedComplaint.longitude}`
                          : "—"
                      }
                    />
                  </>
                )}
              </div>
            </div>
          </SectionPanel>

          {normalizedComplaint.ocrText ? (
            <SectionPanel title="Extracted Image Text (OCR)" icon={FileText}>
              <p className="whitespace-pre-wrap text-sm leading-6 text-muted-foreground">
                {normalizedComplaint.ocrText}
              </p>
            </SectionPanel>
          ) : null}

          {canSeeAIAnalysis && ai ? (
            <SectionPanel title="AI Analysis &amp; Signals" icon={ShieldAlert}>
              <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
                <FieldRow
                  label="Predicted Category"
                  value={<CategoryLabel category={ai.predictedCategory} />}
                />
                <FieldRow
                  label="Predicted Priority"
                  value={ai.predictedPriority}
                />
                <FieldRow label="Sentiment Score" value={ai.sentimentScore} />
                <FieldRow
                  label="Confidence Score"
                  value={
                    ai.confidenceScore != null
                      ? `${(ai.confidenceScore * 100).toFixed(0)}%`
                      : "—"
                  }
                />
                {canSeeFraudSignals ? (
                  <>
                    <FieldRow label="Fraud Level" value={ai.fraudLevel} />
                    <FieldRow
                      label="Fraud Score"
                      value={ai.fraudScore ?? "—"}
                    />
                  </>
                ) : null}
                <FieldRow
                  label="Image Verified"
                  value={ai.imageVerified ? "Yes" : "No"}
                />
                <FieldRow
                  label="Processed At"
                  value={safeDate(ai.processedAt)}
                />
              </div>

              <div className="mt-4 flex items-center gap-2 rounded-md border border-border bg-surface-subtle p-3 text-sm">
                {ai.imageVerified ? (
                  <CheckCircle2
                    className="h-4 w-4 text-success"
                    aria-hidden="true"
                  />
                ) : (
                  <AlertCircle
                    className="h-4 w-4 text-warning"
                    aria-hidden="true"
                  />
                )}
                <span>
                  Image Verification:{" "}
                  <strong className="text-foreground">
                    {ai.imageVerified ? "Verified" : "Not verified"}
                  </strong>
                </span>
              </div>
            </SectionPanel>
          ) : null}

          {canSeeRouting ? (
            <SectionPanel title="Routing &amp; Assignment" icon={UserCog}>
              <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
                <FieldRow
                  label="Officer"
                  value={
                    normalizedComplaint.officer?.firstName
                      ? formatFullName(normalizedComplaint.officer)
                      : normalizedComplaint.officerName ?? "Unassigned"
                  }
                />
                <FieldRow
                  label="Department"
                  value={normalizedComplaint.departmentName}
                />
                <FieldRow
                  label="Deadline"
                  value={safeDate(normalizedComplaint.dueAt)}
                />
                <FieldRow
                  label="Primary Dept Match"
                  value={
                    normalizedComplaint.primaryDepartmentMatch == null
                      ? "—"
                      : normalizedComplaint.primaryDepartmentMatch
                      ? "Yes"
                      : "No"
                  }
                />
                <FieldRow
                  label="Category Match"
                  value={
                    normalizedComplaint.categoryMatch == null
                      ? "—"
                      : normalizedComplaint.categoryMatch
                      ? "Yes"
                      : "No"
                  }
                />
              </div>
            </SectionPanel>
          ) : null}

          {normalizedComplaint.imageUrl ? (
            <SectionPanel title="Uploaded Attachment" icon={ImageIcon}>
              <a
                href={normalizedComplaint.imageUrl}
                target="_blank"
                rel="noreferrer"
                className="block overflow-hidden rounded-md border border-border bg-surface-subtle"
              >
                <img
                  src={normalizedComplaint.imageUrl}
                  alt="Complaint attachment"
                  className="max-h-80 w-full object-cover"
                />
              </a>
            </SectionPanel>
          ) : null}

          {isSuperAdmin && normalizedComplaint.complaintFiles?.length > 0 ? (
            <SectionPanel title="Complaint Files" icon={Paperclip}>
              <div className="space-y-2">
                {normalizedComplaint.complaintFiles.map((file, index) => {
                  const fileUrl = file.url || file.fileUrl;
                  return (
                    <a
                      key={`${fileUrl}-${index}`}
                      href={fileUrl}
                      target="_blank"
                      rel="noreferrer"
                      className="block break-all rounded-md border border-border bg-surface-subtle p-3 text-sm font-medium text-primary hover:underline"
                    >
                      {fileUrl}
                    </a>
                  );
                })}
              </div>
            </SectionPanel>
          ) : null}
        </div>

        {/* Right Sidebar */}
        <div className="space-y-6">
          {canSeeCitizenDetails ? (
            <SectionPanel title="Citizen Details" icon={User}>
              <div className="space-y-3">
                <FieldRow
                  label="Citizen Name"
                  value={
                    normalizedComplaint.citizen
                      ? formatFullName(normalizedComplaint.citizen)
                      : "—"
                  }
                />
                <FieldRow
                  label="Citizen ID"
                  value={
                    normalizedComplaint.citizen?.id ??
                    normalizedComplaint.citizenId
                  }
                />
                <FieldRow
                  label="Email"
                  value={normalizedComplaint.citizen?.email}
                />
                <FieldRow
                  label="Mobile"
                  value={normalizedComplaint.citizen?.mobile}
                />
              </div>
            </SectionPanel>
          ) : null}

          {canSeeOfficerDetails ? (
            <PersonCard
              title="Assigned Officer"
              person={normalizedComplaint.officer}
            />
          ) : null}

          {canSeeGeoDetails ? (
            <SectionPanel title="Location Details" icon={Compass}>
              <div className="space-y-3">
                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                    <MapPin className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Location Hint</span>
                  </div>
                  <p className="mt-1 text-sm text-foreground">
                    {normalizedComplaint.locationHint ?? "—"}
                  </p>
                </div>

                <div className="rounded-md border border-border bg-surface-subtle/50 p-3">
                  <div className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                    <Landmark className="h-3.5 w-3.5" aria-hidden="true" />
                    <span>Coordinates</span>
                  </div>
                  <p className="mt-1 font-mono text-xs text-foreground">
                    {normalizedComplaint.latitude != null &&
                    normalizedComplaint.longitude != null
                      ? `${normalizedComplaint.latitude}, ${normalizedComplaint.longitude}`
                      : "—"}
                  </p>
                </div>

                {mapUrl ? (
                  <Button asChild variant="outline" size="sm" className="w-full">
                    <a href={mapUrl} target="_blank" rel="noreferrer">
                      Open in Google Maps
                    </a>
                  </Button>
                ) : null}
              </div>
            </SectionPanel>
          ) : null}

          <SectionPanel title="Timestamps" icon={ThermometerSun}>
            <div className="space-y-2.5">
              <FieldRow
                label="Created At"
                value={safeDate(normalizedComplaint.createdAt)}
              />
              <FieldRow
                label="Updated At"
                value={safeDate(normalizedComplaint.updatedAt)}
              />
              {normalizedComplaint.assignedAt ? (
                <FieldRow
                  label="Assigned At"
                  value={safeDate(normalizedComplaint.assignedAt)}
                />
              ) : null}
              {normalizedComplaint.dueAt ? (
                <FieldRow
                  label="Due At"
                  value={safeDate(normalizedComplaint.dueAt)}
                />
              ) : null}
            </div>
          </SectionPanel>

          <SectionPanel title="Status History" icon={GitBranch}>
            {normalizedComplaint.statusHistoryItems.length > 0 ? (
              <div className="space-y-3">
                {normalizedComplaint.statusHistoryItems.map((item, index) => (
                  <TimelineItem key={item?.id ?? index} item={item} />
                ))}
              </div>
            ) : (
              <p className="text-sm text-muted-foreground">
                No status updates recorded yet.
              </p>
            )}
          </SectionPanel>

          {normalizedComplaint.transferHistoryItems.length > 0 ? (
            <SectionPanel title="Transfer History" icon={Users}>
              <div className="space-y-3">
                {normalizedComplaint.transferHistoryItems.map((item, index) => (
                  <div
                    key={item?.id ?? index}
                    className="rounded-md border border-border bg-surface-subtle/40 p-3"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <Badge variant="outline">Transfer</Badge>
                      <span className="text-xs text-muted-foreground">
                        {safeDate(item?.transferredAt)}
                      </span>
                    </div>
                    {item?.reason ? (
                      <p className="mt-2 text-sm text-foreground">
                        {item.reason}
                      </p>
                    ) : null}
                    <div className="mt-2.5 grid gap-2">
                      <FieldRow
                        label="From Officer"
                        value={formatFullName(item?.fromOfficer)}
                      />
                      <FieldRow
                        label="To Officer"
                        value={formatFullName(item?.toOfficer)}
                      />
                      <FieldRow
                        label="Transferred By"
                        value={formatFullName(item?.transferredBy)}
                      />
                    </div>
                  </div>
                ))}
              </div>
            </SectionPanel>
          ) : null}

          {normalizedComplaint.assignmentsItems.length > 0 && isSuperAdmin ? (
            <SectionPanel title="Assignments" icon={UserCog}>
              <div className="space-y-3">
                {normalizedComplaint.assignmentsItems.map((item, index) => (
                  <div
                    key={item?.id ?? index}
                    className="grid gap-2 rounded-md border border-border bg-surface-subtle/40 p-3 sm:grid-cols-2"
                  >
                    <FieldRow
                      label="Assignment Type"
                      value={item?.assignmentType}
                    />
                    <FieldRow
                      label="Assignment Status"
                      value={item?.assignmentStatus}
                    />
                    <FieldRow label="Match Score" value={item?.matchScore} />
                    <FieldRow label="Due At" value={safeDate(item?.dueAt)} />
                    <FieldRow
                      label="Accepted At"
                      value={safeDate(item?.acceptedAt)}
                    />
                    <FieldRow
                      label="Closed At"
                      value={safeDate(item?.closedAt)}
                    />
                  </div>
                ))}
              </div>
            </SectionPanel>
          ) : null}
        </div>
      </div>

      {/* Accessible Delete Confirmation Dialog */}
      <Dialog open={confirmDeleteOpen} onOpenChange={setConfirmDeleteOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Delete Complaint</DialogTitle>
            <DialogDescription>
              Are you sure you want to delete complaint #
              {normalizedComplaint.complaintId}? This action cannot be undone.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={() => setConfirmDeleteOpen(false)}
              disabled={deleting}
            >
              Cancel
            </Button>
            <Button
              type="button"
              variant="destructive"
              onClick={handleDeleteConfirm}
              disabled={deleting}
            >
              {deleting ? "Deleting..." : "Confirm Delete"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
