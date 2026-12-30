import React, { useCallback, useEffect, useRef, useState } from "react";
import { useParams } from "react-router-dom";
import {
  AlertCircle,
  CheckCircle2,
  ClipboardEdit,
  Image as ImageIcon,
  Info,
  Loader2,
  Upload,
  X,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import RequiredLabel from "@/components/ui/RequiredLabel";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { PageHeading, SectionPanel } from "@/components/common";
import ComplaintDetails from "../ComplaintDetails";
import { updateComplaintStatusRequest } from "@/services/complaintService";
import { getComplaintByIdForRole } from "@/services/roleApisService";
import useAuthStore from "@/store/useAuthStore";
import { toast } from "sonner";

export default function ComplaintManagementDetails() {
  const { complaintId } = useParams();
  const fileInputRef = useRef(null);

  const [complaint, setComplaint] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [updating, setUpdating] = useState(false);

  const [status, setStatus] = useState("");
  const [remarks, setRemarks] = useState("");
  const [image, setImage] = useState(null);

  const userRole = (useAuthStore((s) => s.user?.role) || "").toUpperCase();
  const isOfficer = userRole === "OFFICER";

  const fetchComplaint = useCallback(async () => {
    if (!complaintId || !userRole) return;
    try {
      setLoading(true);
      setError("");
      const c = await getComplaintByIdForRole(complaintId, userRole);
      setComplaint(c);
      setStatus(c?.status || "");
    } catch (e) {
      setError(
        typeof e === "string"
          ? e
          : e?.message || "Unable to load complaint details."
      );
    } finally {
      setLoading(false);
    }
  }, [complaintId, userRole]);

  useEffect(() => {
    fetchComplaint();
  }, [fetchComplaint]);

  const handleFileChange = (e) => {
    const file = e.target.files?.[0];
    if (file) setImage(file);
  };

  const removeFile = () => {
    setImage(null);
    if (fileInputRef.current) fileInputRef.current.value = "";
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!complaint) return;

    if (!status) {
      toast.error("Please select a status.");
      return;
    }

    try {
      setUpdating(true);

      const formData = new FormData();
      formData.append("status", status);
      formData.append("remarks", remarks.trim());

      if (image) {
        formData.append("image", image);
      }

      const updated = await updateComplaintStatusRequest(complaintId, formData);

      setComplaint(updated);
      setRemarks("");
      setImage(null);
      setStatus(updated?.status || status);

      if (fileInputRef.current) fileInputRef.current.value = "";

      toast.success("Complaint status updated successfully.");
    } catch (err) {
      toast.error(
        typeof err === "string"
          ? err
          : err?.message || "Failed to update complaint status."
      );
    } finally {
      setUpdating(false);
    }
  };

  const isResolved = complaint?.status === "RESOLVED";

  if (loading) {
    return (
      <div className="space-y-6">
        <PageHeading
          sectionLabel={`Staff Management • #${complaintId}`}
          title="Complaint Management"
          description="Loading complaint record and workflow controls..."
        />
        <Skeleton className="h-72 w-full" />
      </div>
    );
  }

  if (error || !complaint) {
    return (
      <div className="space-y-6">
        <PageHeading
          sectionLabel={`Staff Management • #${complaintId}`}
          title="Complaint Management"
          description="Complaint record could not be retrieved."
        />
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Complaint not found</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{error || "We could not load the complaint details."}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={fetchComplaint}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <ComplaintDetails key={complaint?.updatedAt || complaint?.status || "detail"} />

      {isOfficer ? (
        <SectionPanel
          title="Officer Status Update"
          description="Record work progress, resolution remarks, and optional supporting proof."
          icon={ClipboardEdit}
        >
          <form
            onSubmit={handleSubmit}
            encType="multipart/form-data"
            className="space-y-4"
          >
            <div className="grid gap-4 md:grid-cols-2">
              <div className="space-y-1.5">
                <RequiredLabel htmlFor="officer-status-select" required>
                  Update Status
                </RequiredLabel>
                <Select
                  value={status}
                  onValueChange={setStatus}
                  disabled={isResolved || updating}
                >
                  <SelectTrigger id="officer-status-select">
                    <SelectValue placeholder="Select status" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                    <SelectItem value="RESOLVED">Resolved</SelectItem>
                    <SelectItem value="REJECTED">Rejected</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>

            <div className="space-y-1.5">
              <label
                htmlFor="officer-resolution-remarks"
                className="text-sm font-medium text-foreground"
              >
                Resolution Note
              </label>
              <Textarea
                id="officer-resolution-remarks"
                value={remarks}
                onChange={(e) => setRemarks(e.target.value)}
                placeholder="Add action taken, field inspection summary, or closure notes..."
                className="min-h-28"
                disabled={isResolved || updating}
              />
            </div>

            <div className="space-y-2">
              <label
                htmlFor="officer-proof-upload"
                className="text-sm font-medium text-foreground"
              >
                Upload Proof of Resolution (Optional)
              </label>

              <input
                id="officer-proof-upload"
                ref={fileInputRef}
                type="file"
                accept="image/*,.pdf"
                className="hidden"
                onChange={handleFileChange}
                disabled={isResolved || updating}
              />

              <div className="rounded-md border border-dashed border-border bg-surface-subtle/50 p-4">
                <div className="flex flex-wrap items-center gap-3">
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={() => fileInputRef.current?.click()}
                    disabled={isResolved || updating}
                  >
                    <Upload className="h-4 w-4" aria-hidden="true" />
                    <span>Upload File</span>
                  </Button>

                  <span className="text-xs text-muted-foreground">
                    Attach photo or PDF proof (PNG, JPG, PDF).
                  </span>
                </div>

                {image ? (
                  <div className="mt-3 flex items-center justify-between rounded-md border border-border bg-card px-3.5 py-2.5">
                    <div className="flex min-w-0 items-center gap-2.5">
                      <ImageIcon
                        className="h-4 w-4 shrink-0 text-primary"
                        aria-hidden="true"
                      />
                      <div className="min-w-0">
                        <p className="truncate text-sm font-medium text-foreground">
                          {image.name}
                        </p>
                        <p className="text-xs text-muted-foreground">
                          {(image.size / 1024 / 1024).toFixed(2)} MB
                        </p>
                      </div>
                    </div>

                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      onClick={removeFile}
                      disabled={updating}
                      aria-label="Remove selected proof file"
                    >
                      <X className="h-4 w-4" aria-hidden="true" />
                    </Button>
                  </div>
                ) : null}
              </div>
            </div>

            {isResolved ? (
              <Alert variant="success">
                <CheckCircle2 className="h-4 w-4" aria-hidden="true" />
                <AlertDescription>
                  This complaint is marked Resolved and cannot be modified further.
                </AlertDescription>
              </Alert>
            ) : null}

            <div className="flex flex-wrap items-center gap-2 border-t border-border pt-4">
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  setStatus(complaint.status || "");
                  setRemarks("");
                  setImage(null);
                  if (fileInputRef.current) fileInputRef.current.value = "";
                }}
                disabled={updating}
              >
                Reset
              </Button>

              <Button type="submit" disabled={updating || isResolved}>
                {updating ? (
                  <>
                    <Loader2
                      className="h-4 w-4 animate-spin"
                      aria-hidden="true"
                    />
                    <span>Updating...</span>
                  </>
                ) : (
                  <span>Save Status Update</span>
                )}
              </Button>
            </div>
          </form>
        </SectionPanel>
      ) : (
        <Alert variant="info">
          <Info className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Administrative View Only</AlertTitle>
          <AlertDescription>
            Status updates in the current frontend service are bound to the
            assigned officer endpoint, and department reassignment, priority
            override, internal notes, or escalation actions are not wired in the
            frontend service layer.
          </AlertDescription>
        </Alert>
      )}
    </div>
  );
}
