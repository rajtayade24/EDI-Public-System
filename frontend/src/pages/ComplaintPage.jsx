import React, { useEffect, useMemo, useRef, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  AlertCircle,
  BadgeCheck,
  ClipboardList,
  Clock3,
  Cpu,
  FilePlus2,
  ImagePlus,
  Send,
  ShieldAlert,
  UploadCloud,
  X,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Skeleton } from "@/components/ui/skeleton";
import RequiredLabel from "@/components/ui/RequiredLabel";
import StatCard from "@/components/StatCard";
import ComplaintMapPicker from "@/components/ComplaintMapPicker";
import {
  CategoryLabel,
  EmptyState,
  PageBreadcrumb,
  PageContainer,
  PageHeading,
  PriorityBadge,
  SectionPanel,
  StatusBadge,
} from "@/components/common";
import {
  analyzeComplaint,
  getComplaintSummary,
  getMyComplaints,
} from "@/services/complaintService";
import useAuthStore from "@/store/useAuthStore";
import { toast } from "sonner";

const roleDashboardMap = {
  OFFICER: { path: "/officer/dashboard", label: "Officer Dashboard" },
  DEPARTMENT_ADMIN: { path: "/admin/dashboard", label: "Admin Dashboard" },
  SUPER_ADMIN: { path: "/super-admin/dashboard", label: "Super Admin Dashboard" },
};

export default function ComplaintPage() {
  const userRole = (useAuthStore((s) => s.user?.role) || "").toUpperCase();
  const isCitizen = userRole === "CITIZEN";

  const [form, setForm] = useState({
    complaintText: "",
    image: null,
    latitude: "",
    longitude: "",
    locationHint: "",
  });

  const navigate = useNavigate();
  const fileInputRef = useRef(null);

  const [isDragging, setIsDragging] = useState(false);
  const [selectedImageName, setSelectedImageName] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [previewImage, setPreviewImage] = useState("");
  const [success, setSuccess] = useState(false);
  const [successMessage, setSuccessMessage] = useState("");
  const [complaintSummary, setComplaintSummary] = useState(null);
  const [recentComplaints, setRecentComplaints] = useState([]);
  const [sidebarLoading, setSidebarLoading] = useState(true);
  const [sidebarError, setSidebarError] = useState("");

  useEffect(() => {
    if (!isCitizen) {
      setSidebarLoading(false);
      return;
    }

    let active = true;
    const fetchCitizenOverview = async () => {
      setSidebarLoading(true);
      setSidebarError("");
      try {
        const [summaryData, myList] = await Promise.all([
          getComplaintSummary(),
          getMyComplaints(),
        ]);
        if (!active) return;
        setComplaintSummary(summaryData || null);
        setRecentComplaints(Array.isArray(myList) ? myList.slice(0, 3) : []);
      } catch (err) {
        if (!active) return;
        setSidebarError(
          typeof err === "string"
            ? err
            : err?.message || "Unable to load your complaint summary."
        );
      } finally {
        if (active) setSidebarLoading(false);
      }
    };

    fetchCitizenOverview();
    return () => {
      active = false;
    };
  }, [isCitizen]);

  useEffect(() => {
    return () => {
      if (previewImage) {
        URL.revokeObjectURL(previewImage);
      }
    };
  }, [previewImage]);

  const stats = useMemo(
    () => [
      {
        title: "Total Complaints",
        value: complaintSummary?.totalComplaints ?? 0,
        description: "All submitted complaints",
        icon: ClipboardList,
      },
      {
        title: "Open Complaints",
        value: complaintSummary?.openComplaints ?? 0,
        description: "Pending resolution",
        icon: Clock3,
      },
      {
        title: "Resolved",
        value: complaintSummary?.resolvedComplaints ?? 0,
        description: "Closed successfully",
        icon: BadgeCheck,
      },
    ],
    [complaintSummary]
  );

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  };

  const clearSelectedImage = () => {
    if (previewImage) {
      URL.revokeObjectURL(previewImage);
    }
    setPreviewImage("");
    setSelectedImageName("");
    setForm((prev) => ({
      ...prev,
      image: null,
    }));

    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const handleImageUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    if (previewImage) {
      URL.revokeObjectURL(previewImage);
    }

    const localPreview = URL.createObjectURL(file);
    setPreviewImage(localPreview);
    setSelectedImageName(file.name);
    setForm((prev) => ({
      ...prev,
      image: file,
    }));
  };

  const handleDrop = (e) => {
    e.preventDefault();
    e.stopPropagation();
    setIsDragging(false);

    const file = e.dataTransfer.files?.[0];
    if (!file || !file.type.startsWith("image/")) {
      toast.error("Please drop a valid image file.");
      return;
    }

    if (previewImage) {
      URL.revokeObjectURL(previewImage);
    }

    const localPreview = URL.createObjectURL(file);
    setPreviewImage(localPreview);
    setSelectedImageName(file.name);
    setForm((prev) => ({
      ...prev,
      image: file,
    }));
  };

  const handleLocationChange = ({ latitude, longitude, locationHint }) => {
    setForm((prev) => ({
      ...prev,
      latitude,
      longitude,
      locationHint: locationHint || prev.locationHint,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setSuccess(false);
    setSuccessMessage("");

    try {
      if (!form.latitude || !form.longitude) {
        const msg = "Please select or allow complaint location coordinates to continue.";
        setSuccess(false);
        setSuccessMessage(msg);
        toast.error(msg);
        setSubmitting(false);
        return;
      }
      if (!form.image) {
        const msg = "Please select a complaint image.";
        setSuccess(false);
        setSuccessMessage(msg);
        toast.error(msg);
        setSubmitting(false);
        return;
      }

      const payload = {
        complaintText: form.complaintText,
        image: form.image,
        latitude: form.latitude ? Number(form.latitude) : null,
        longitude: form.longitude ? Number(form.longitude) : null,
        locationHint: form.locationHint,
      };

      await analyzeComplaint(payload);

      setSuccess(true);
      setSuccessMessage("Complaint submitted successfully.");
      toast.success("Complaint submitted successfully.");
      clearSelectedImage();
      navigate("/citizen/my-complaints");
    } catch (err) {
      const errorText =
        typeof err === "string"
          ? err
          : err?.message || "Failed to submit complaint. Please try again.";
      setSuccess(false);
      setSuccessMessage(errorText);
      toast.error(errorText);
    } finally {
      setSubmitting(false);
    }
  };

  if (!isCitizen) {
    const dashboardTarget = roleDashboardMap[userRole];
    return (
      <PageContainer className="space-y-6 py-8">
        <PageBreadcrumb
          items={[
            { label: "Home", to: "/" },
            { label: "Register Complaint" },
          ]}
        />
        <PageHeading
          sectionLabel="Access Boundary"
          title="Citizen Complaint Registration"
          description="Complaint submission is restricted to Citizen accounts."
        />
        <Alert variant="warning">
          <ShieldAlert className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Citizen role required</AlertTitle>
          <AlertDescription className="mt-1 space-y-3">
            <p>
              Your current account role ({userRole || "Unknown"}) is authorized for
              administrative or officer workflows, not citizen grievance filing.
            </p>
            {dashboardTarget ? (
              <Button asChild size="sm">
                <Link to={dashboardTarget.path}>Go to {dashboardTarget.label}</Link>
              </Button>
            ) : null}
          </AlertDescription>
        </Alert>
      </PageContainer>
    );
  }

  return (
    <PageContainer className="space-y-6 py-8">
      <PageBreadcrumb
        items={[
          { label: "Home", to: "/" },
          { label: "Citizen Portal", to: "/citizen/dashboard" },
          { label: "Register Complaint" },
        ]}
      />

      <PageHeading
        sectionLabel="Citizen Grievance Filing"
        title="Register a New Complaint"
        description="Complete the description, pin the incident location, and attach supporting image evidence."
        actions={
          <>
            <Button asChild variant="outline" size="sm">
              <Link to="/citizen/dashboard">Citizen Dashboard</Link>
            </Button>
            <Button asChild variant="outline" size="sm">
              <Link to="/citizen/my-complaints">My Complaints</Link>
            </Button>
          </>
        }
      />

      {/* Live Mini Summary */}
      {sidebarLoading ? (
        <div className="grid gap-4 md:grid-cols-3">
          <Skeleton className="h-24 w-full" />
          <Skeleton className="h-24 w-full" />
          <Skeleton className="h-24 w-full" />
        </div>
      ) : (
        <div className="grid gap-4 md:grid-cols-3">
          {stats.map((item) => (
            <StatCard key={item.title} {...item} />
          ))}
        </div>
      )}

      <div className="grid gap-6 xl:grid-cols-12">
        {/* Main Registration Form */}
        <div className="xl:col-span-8">
          <SectionPanel
            title="Complaint Submission Form"
            description="Fields marked with an asterisk (*) are required before submission."
            icon={FilePlus2}
          >
            <form onSubmit={handleSubmit} className="space-y-6">
              {/* Step 1: Description */}
              <div className="space-y-3 rounded-md border border-border bg-surface-subtle/40 p-4">
                <div className="flex items-center gap-2">
                  <span className="inline-flex h-6 items-center rounded-sm bg-primary px-2 text-xs font-semibold text-primary-foreground">
                    1
                  </span>
                  <h3 className="text-sm font-semibold text-foreground">
                    Issue Description
                  </h3>
                </div>

                <div className="space-y-1.5">
                  <RequiredLabel htmlFor="complaintText" required>
                    Complaint Description
                  </RequiredLabel>
                  <Textarea
                    id="complaintText"
                    name="complaintText"
                    value={form.complaintText}
                    onChange={handleChange}
                    placeholder="Describe the public-service issue clearly, including landmarks and duration..."
                    className="min-h-32"
                    required
                  />
                  <p className="text-xs text-muted-foreground">
                    Clear factual details help department staff review and assign
                    your complaint accurately.
                  </p>
                </div>
              </div>

              {/* Step 2: Location & Map */}
              <div className="space-y-3 rounded-md border border-border bg-surface-subtle/40 p-4">
                <div className="flex items-center gap-2">
                  <span className="inline-flex h-6 items-center rounded-sm bg-primary px-2 text-xs font-semibold text-primary-foreground">
                    2
                  </span>
                  <h3 className="text-sm font-semibold text-foreground">
                    Complaint Location
                  </h3>
                </div>

                <div className="space-y-2">
                  <RequiredLabel htmlFor="locationHint" required>
                    Select Location on Map or Use Current Coordinates
                  </RequiredLabel>
                  <ComplaintMapPicker
                    apiKey={import.meta.env.VITE_GOOGLE_MAPS_API_KEY}
                    latitude={form.latitude}
                    longitude={form.longitude}
                    locationHint={form.locationHint}
                    onLocationChange={handleLocationChange}
                  />
                </div>
              </div>

              {/* Step 3: Image Attachment */}
              <div className="space-y-3 rounded-md border border-border bg-surface-subtle/40 p-4">
                <div className="flex items-center gap-2">
                  <span className="inline-flex h-6 items-center rounded-sm bg-primary px-2 text-xs font-semibold text-primary-foreground">
                    3
                  </span>
                  <h3 className="text-sm font-semibold text-foreground">
                    Supporting Image Evidence
                  </h3>
                </div>

                {previewImage ? (
                  <div className="overflow-hidden rounded-md border border-border bg-card">
                    <div className="relative">
                      <img
                        src={previewImage}
                        alt="Selected complaint preview"
                        className="h-64 w-full object-cover"
                      />
                      <button
                        type="button"
                        onClick={clearSelectedImage}
                        className="absolute right-3 top-3 inline-flex h-8 w-8 items-center justify-center rounded-md bg-slate-900/80 text-white transition-colors hover:bg-slate-900"
                        aria-label="Remove selected image"
                      >
                        <X className="h-4 w-4" aria-hidden="true" />
                      </button>
                    </div>
                    <div className="flex flex-wrap items-center justify-between gap-3 border-t border-border p-3.5">
                      <div className="min-w-0">
                        <p className="truncate text-sm font-medium text-foreground">
                          {selectedImageName || "Complaint image"}
                        </p>
                        <p className="text-xs text-muted-foreground">
                          Ready for upload with your complaint.
                        </p>
                      </div>
                      <div className="flex gap-2">
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          onClick={() => fileInputRef.current?.click()}
                        >
                          Change Image
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="sm"
                          onClick={clearSelectedImage}
                        >
                          Remove
                        </Button>
                      </div>
                    </div>
                  </div>
                ) : (
                  <div
                    className={`rounded-md border border-dashed p-6 text-center transition-colors ${
                      isDragging
                        ? "border-primary bg-primary/5"
                        : "border-border bg-card"
                    }`}
                    onDragOver={(e) => {
                      e.preventDefault();
                      setIsDragging(true);
                    }}
                    onDragLeave={() => setIsDragging(false)}
                    onDrop={handleDrop}
                  >
                    <div className="mx-auto flex h-10 w-10 items-center justify-center rounded-md border border-border bg-surface-subtle text-primary">
                      <ImagePlus className="h-5 w-5" aria-hidden="true" />
                    </div>
                    <div className="mt-3 space-y-1">
                      <RequiredLabel required>
                        Upload complaint image
                      </RequiredLabel>
                      <p className="text-xs text-muted-foreground">
                        Drag and drop an image here, or choose a file (PNG, JPG,
                        JPEG, WEBP).
                      </p>
                    </div>
                    <div className="mt-4">
                      <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={() => fileInputRef.current?.click()}
                      >
                        <UploadCloud className="h-4 w-4" aria-hidden="true" />
                        <span>Choose Image</span>
                      </Button>
                    </div>
                  </div>
                )}

                <Input
                  ref={fileInputRef}
                  type="file"
                  accept="image/*"
                  onChange={handleImageUpload}
                  className="hidden"
                />
              </div>

              {!submitting && successMessage ? (
                <Alert
                  variant={success ? "success" : "destructive"}
                  aria-live="polite"
                >
                  {success ? (
                    <BadgeCheck className="h-4 w-4" aria-hidden="true" />
                  ) : (
                    <AlertCircle className="h-4 w-4" aria-hidden="true" />
                  )}
                  <AlertDescription>{successMessage}</AlertDescription>
                </Alert>
              ) : null}

              {/* Step 4: Submit */}
              <div className="flex flex-wrap items-center justify-between gap-3 border-t border-border pt-4">
                <p className="text-xs text-muted-foreground">
                  Upon submission, you will be redirected to My Complaints to track
                  your record.
                </p>
                <Button type="submit" size="lg" disabled={submitting}>
                  <Send className="h-4 w-4" aria-hidden="true" />
                  <span>{submitting ? "Submitting..." : "Submit Complaint"}</span>
                </Button>
              </div>
            </form>
          </SectionPanel>
        </div>

        {/* Right Sidebar: Real Recent Complaints & Factual AI Notice */}
        <div className="space-y-6 xl:col-span-4">
          <SectionPanel
            title="AI-Assisted Triage Notice"
            icon={Cpu}
          >
            <p className="text-sm leading-6 text-muted-foreground">
              After submission, the classification service analyses your
              complaint text, image, and location metadata to suggest a department
              category and priority level. Final review and resolution updates are
              handled by assigned department staff.
            </p>
          </SectionPanel>

          <SectionPanel
            title="Your Recent Complaints"
            description="Latest submissions from your account"
            actions={
              <Button asChild variant="outline" size="sm">
                <Link to="/citizen/my-complaints">View All</Link>
              </Button>
            }
          >
            {sidebarLoading ? (
              <div className="space-y-3">
                <Skeleton className="h-20 w-full" />
                <Skeleton className="h-20 w-full" />
              </div>
            ) : sidebarError ? (
              <Alert variant="destructive">
                <AlertCircle className="h-4 w-4" aria-hidden="true" />
                <AlertDescription>{sidebarError}</AlertDescription>
              </Alert>
            ) : recentComplaints.length === 0 ? (
              <EmptyState
                title="No complaints yet"
                description="Your submitted complaints will appear here."
              />
            ) : (
              <div className="space-y-3">
                {recentComplaints.map((item) => (
                  <div
                    key={item.complaintId}
                    className="rounded-md border border-border bg-background p-3.5"
                  >
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <span className="font-mono text-xs font-medium text-muted-foreground">
                        {item.complaintId}
                      </span>
                      <StatusBadge status={item.status} />
                    </div>
                    <h4 className="mt-1.5 text-sm font-semibold text-foreground">
                      {item.title}
                    </h4>
                    <div className="mt-2 flex flex-wrap items-center gap-1.5">
                      {item.category ? (
                        <CategoryLabel category={item.category} asBadge />
                      ) : null}
                      {item.priority ? (
                        <PriorityBadge priority={item.priority} />
                      ) : null}
                    </div>
                    <div className="mt-2.5 flex gap-2 border-t border-border pt-2">
                      <Button asChild variant="outline" size="sm" className="h-7 text-xs">
                        <Link to={`/citizen/complaints/${item.complaintId}`}>
                          Details
                        </Link>
                      </Button>
                      <Button asChild variant="ghost" size="sm" className="h-7 text-xs">
                        <Link to={`/citizen/complaints/${item.complaintId}/track`}>
                          Track
                        </Link>
                      </Button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </SectionPanel>
        </div>
      </div>
    </PageContainer>
  );
}
