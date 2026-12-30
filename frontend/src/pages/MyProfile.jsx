import React, { useCallback, useEffect, useMemo, useState } from "react";
import {
  AlertCircle,
  BadgeCheck,
  CalendarDays,
  CheckCircle2,
  Copy,
  Edit3,
  Home,
  Lock,
  Mail,
  Phone,
  Save,
  ShieldCheck,
  User,
  Users,
} from "lucide-react";
import { toast } from "sonner";
import { api } from "@/services/api";
import { requestMe } from "@/services/authService";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Separator } from "@/components/ui/separator";
import { Skeleton } from "@/components/ui/skeleton";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import AddressCard from "@/components/AddressCard";
import {
  PageBreadcrumb,
  PageContainer,
  PageHeading,
  SectionPanel,
} from "@/components/common";
import { formatDate } from "@/utils/formatDate";
import { initials } from "@/utils/initials";
import { copyText } from "@/utils/copyText";
import useAuthStore from "@/store/useAuthStore";

const emptyAddress = {
  line1: "",
  line2: "",
  city: "",
  state: "",
  pincode: "",
  country: "INDIA",
};

const emptyProfile = {
  email: "",
  mobile: "",
  firstName: "",
  middleName: "",
  lastName: "",
  addresses: [emptyAddress],
  roles: [],
  active: true,
  createdAt: "",
};

const dashboardByRole = {
  CITIZEN: { label: "Citizen Portal", to: "/citizen/dashboard" },
  OFFICER: { label: "Officer Portal", to: "/officer/dashboard" },
  DEPARTMENT_ADMIN: { label: "Department Admin", to: "/admin/dashboard" },
  SUPER_ADMIN: { label: "Super Admin Console", to: "/super-admin/dashboard" },
};

function ProfileField({
  label,
  icon,
  value,
  onChange,
  name,
  placeholder,
  type = "text",
  readOnly = false,
}) {
  const IconComponent = icon;

  return (
    <div className="space-y-1.5">
      <Label htmlFor={name}>{label}</Label>
      <div className="relative">
        {IconComponent ? (
          <IconComponent
            className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
            aria-hidden="true"
          />
        ) : null}
        <Input
          id={name}
          name={name}
          type={type}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          readOnly={readOnly}
          className={`${IconComponent ? "pl-9" : ""} ${
            readOnly ? "bg-muted/60" : ""
          }`}
        />
      </div>
    </div>
  );
}

export default function MyProfile() {
  const authRole = (useAuthStore((s) => s.user?.role) || "").toUpperCase();
  const [profile, setProfile] = useState(emptyProfile);
  const [draft, setDraft] = useState(emptyProfile);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");
  const [saving, setSaving] = useState(false);
  const [editing, setEditing] = useState(false);
  const [message, setMessage] = useState("");

  const fetchProfile = useCallback(async () => {
    setLoading(true);
    setLoadError("");
    setMessage("");
    try {
      const { user } = await requestMe();
      const normalized = {
        email: user.email || "",
        mobile: user.mobile || "",
        firstName: user.firstName || "",
        middleName: user.middleName || "",
        lastName: user.lastName || "",
        addresses:
          Array.isArray(user.addresses) && user.addresses.length > 0
            ? user.addresses
            : [emptyAddress],
        roles: Array.isArray(user?.roles) ? user.roles : [],
        active: user?.active ?? true,
        createdAt: user.createdAt || "",
      };

      setProfile(normalized);
      setDraft(normalized);
    } catch (error) {
      console.error(error);
      const errText =
        error?.response?.data?.message ||
        error?.message ||
        "Could not load profile.";
      setLoadError(errText);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchProfile();
  }, [fetchProfile]);

  const roleList = useMemo(() => profile.roles || [], [profile.roles]);

  const handleBasicChange = (e) => {
    const { name, value } = e.target;
    setDraft((prev) => ({ ...prev, [name]: value }));
  };

  const handleAddressChange = (index, key, value) => {
    setDraft((prev) => {
      const next = [...prev.addresses];
      next[index] = { ...next[index], [key]: value };
      return { ...prev, addresses: next };
    });
  };

  const addAddress = () => {
    setDraft((prev) => ({
      ...prev,
      addresses: [...prev.addresses, { ...emptyAddress }],
    }));
  };

  const removeAddress = (index) => {
    setDraft((prev) => ({
      ...prev,
      addresses: prev.addresses.filter((_, i) => i !== index),
    }));
  };

  const cancelEdit = () => {
    setDraft(profile);
    setEditing(false);
    setMessage("");
  };

  const saveProfile = async () => {
    if (!draft.firstName.trim() || !draft.lastName.trim() || !draft.mobile.trim()) {
      const validationMsg =
        "First name, last name, and mobile number are required.";
      setMessage(validationMsg);
      toast.error(validationMsg);
      return;
    }

    setSaving(true);
    setMessage("");

    try {
      const payload = {
        firstName: draft.firstName,
        middleName: draft.middleName,
        lastName: draft.lastName,
        mobile: draft.mobile,
        addresses: draft.addresses,
      };

      const res = await api.put("/auth/me", payload);
      const updated = res.data || draft;

      const normalized = {
        email: updated.email || draft.email,
        mobile: updated.mobile || draft.mobile,
        firstName: updated.firstName || draft.firstName,
        middleName: updated.middleName || draft.middleName,
        lastName: updated.lastName || draft.lastName,
        addresses:
          Array.isArray(updated.addresses) && updated.addresses.length > 0
            ? updated.addresses
            : draft.addresses,
        roles: Array.isArray(updated.roles) ? updated.roles : draft.roles,
        active: updated?.active ?? draft.active,
        createdAt: updated.createdAt || draft.createdAt,
      };

      setProfile(normalized);
      setDraft(normalized);
      setEditing(false);
      toast.success("Profile updated successfully");
    } catch (error) {
      console.error(error);
      const text =
        error?.response?.data?.message ||
        error?.message ||
        "Could not update profile.";
      setMessage(text);
      toast.error(text);
    } finally {
      setSaving(false);
    }
  };

  const displayName = `${profile.firstName || "User"} ${
    profile.lastName || "Profile"
  }`.trim();
  const dashboardCrumb = dashboardByRole[authRole];

  const breadcrumbs = [
    { label: "Home", to: "/" },
    ...(dashboardCrumb ? [dashboardCrumb] : []),
    { label: "My Profile" },
  ];

  if (loading) {
    return (
      <PageContainer className="space-y-6 py-8">
        <PageBreadcrumb items={breadcrumbs} />
        <PageHeading
          sectionLabel="Account Profile"
          title="My Profile"
          description="Loading your account and address details..."
        />
        <div className="grid gap-6 lg:grid-cols-3">
          <Skeleton className="h-72 lg:col-span-1" />
          <Skeleton className="h-72 lg:col-span-2" />
        </div>
      </PageContainer>
    );
  }

  if (loadError) {
    return (
      <PageContainer className="space-y-6 py-8">
        <PageBreadcrumb items={breadcrumbs} />
        <PageHeading
          sectionLabel="Account Management"
          title="My Profile"
          description="View and manage your account details and saved addresses."
        />
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertTitle>Unable to load profile</AlertTitle>
          <AlertDescription className="mt-1 flex flex-wrap items-center justify-between gap-3">
            <span>{loadError}</span>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={fetchProfile}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      </PageContainer>
    );
  }

  return (
    <PageContainer className="space-y-6 py-8">
      <PageBreadcrumb items={breadcrumbs} />

      <PageHeading
        sectionLabel="Account Management"
        title="My Profile"
        description={`Manage personal details and addresses for ${displayName}.`}
        actions={
          editing ? (
            <>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={cancelEdit}
                disabled={saving}
              >
                Cancel
              </Button>
              <Button
                type="button"
                size="sm"
                onClick={saveProfile}
                disabled={saving}
              >
                <Save className="h-4 w-4" aria-hidden="true" />
                <span>{saving ? "Saving..." : "Save Changes"}</span>
              </Button>
            </>
          ) : (
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => setEditing(true)}
            >
              <Edit3 className="h-4 w-4" aria-hidden="true" />
              <span>Edit Profile</span>
            </Button>
          )
        }
      />

      {message ? (
        <Alert variant="destructive" aria-live="polite">
          <AlertCircle className="h-4 w-4" aria-hidden="true" />
          <AlertDescription>{message}</AlertDescription>
        </Alert>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        {/* Account Summary */}
        <SectionPanel
          className="lg:col-span-1"
          title="Account Summary"
          icon={User}
        >
          <div className="space-y-4">
            <div className="flex items-center gap-3 rounded-md border border-border bg-surface-subtle p-3.5">
              <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-md bg-primary text-base font-bold text-primary-foreground">
                {initials(profile.firstName, profile.lastName)}
              </div>
              <div className="min-w-0">
                <p className="truncate text-sm font-semibold text-foreground">
                  {displayName}
                </p>
                <div className="mt-1 flex flex-wrap gap-1.5">
                  {roleList.length > 0 ? (
                    roleList.map((role) => (
                      <Badge key={role} variant="secondary">
                        <ShieldCheck className="h-3 w-3" aria-hidden="true" />
                        <span>{role}</span>
                      </Badge>
                    ))
                  ) : (
                    <Badge variant="secondary">
                      {authRole || "CITIZEN"}
                    </Badge>
                  )}
                </div>
              </div>
            </div>

            <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                <Mail className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Email</span>
              </div>
              <div className="mt-1.5 flex items-center justify-between gap-2">
                <p className="break-all text-sm font-medium text-foreground">
                  {profile.email || "N/A"}
                </p>
                <Button
                  type="button"
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8 shrink-0"
                  aria-label="Copy email address"
                  onClick={() => {
                    copyText(
                      profile.email,
                      "Email Copied",
                      "Failed to copy email"
                    );
                  }}
                >
                  <Copy className="h-4 w-4" aria-hidden="true" />
                </Button>
              </div>
            </div>

            <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                <Phone className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Mobile</span>
              </div>
              <p className="mt-1.5 text-sm font-medium text-foreground">
                {profile.mobile || "N/A"}
              </p>
            </div>

            <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                <CalendarDays className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Member Since</span>
              </div>
              <p className="mt-1.5 text-sm font-medium text-foreground">
                {profile.createdAt ? formatDate(profile.createdAt) : "—"}
              </p>
            </div>

            <div className="rounded-md border border-border bg-surface-subtle/50 p-3.5">
              <div className="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-muted-foreground">
                <Lock className="h-3.5 w-3.5" aria-hidden="true" />
                <span>Security</span>
              </div>
              <p className="mt-1.5 text-xs leading-5 text-muted-foreground">
                Your email address is locked to your verified account identity.
              </p>
            </div>
          </div>
        </SectionPanel>

        {/* Editable Tabs */}
        <SectionPanel
          className="lg:col-span-2"
          title="Profile Details"
          description={
            editing
              ? "Editing mode enabled. Save your changes when finished."
              : "Click Edit Profile above to update your name, mobile number, or addresses."
          }
          icon={BadgeCheck}
        >
          <Tabs defaultValue="basic" className="w-full">
            <TabsList className="grid h-10 w-full grid-cols-3 rounded-md bg-muted p-1">
              <TabsTrigger value="basic" className="rounded-sm text-sm">
                Basic Info
              </TabsTrigger>
              <TabsTrigger value="address" className="rounded-sm text-sm">
                Addresses
              </TabsTrigger>
              <TabsTrigger value="account" className="rounded-sm text-sm">
                Account
              </TabsTrigger>
            </TabsList>

            <TabsContent value="basic" className="mt-5 space-y-4">
              <div className="grid gap-4 md:grid-cols-2">
                <ProfileField
                  label="First Name"
                  icon={User}
                  value={editing ? draft.firstName : profile.firstName}
                  onChange={handleBasicChange}
                  name="firstName"
                  placeholder="First name"
                  readOnly={!editing}
                />
                <ProfileField
                  label="Middle Name"
                  icon={User}
                  value={editing ? draft.middleName : profile.middleName}
                  onChange={handleBasicChange}
                  name="middleName"
                  placeholder="Middle name"
                  readOnly={!editing}
                />
                <ProfileField
                  label="Last Name"
                  icon={User}
                  value={editing ? draft.lastName : profile.lastName}
                  onChange={handleBasicChange}
                  name="lastName"
                  placeholder="Last name"
                  readOnly={!editing}
                />
                <ProfileField
                  label="Mobile Number"
                  icon={Phone}
                  value={editing ? draft.mobile : profile.mobile}
                  onChange={handleBasicChange}
                  name="mobile"
                  placeholder="Mobile number"
                  readOnly={!editing}
                />
              </div>

              <div className="space-y-1.5">
                <Label htmlFor="profile-email-readonly">Email Address</Label>
                <div className="relative">
                  <Mail
                    className="pointer-events-none absolute left-3 top-3 h-4 w-4 text-muted-foreground"
                    aria-hidden="true"
                  />
                  <Input
                    id="profile-email-readonly"
                    value={profile.email}
                    readOnly
                    className="bg-muted/60 pl-9"
                  />
                </div>
                <p className="text-xs text-muted-foreground">
                  Email is read-only and managed through account verification.
                </p>
              </div>
            </TabsContent>

            <TabsContent value="address" className="mt-5 space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <h3 className="text-sm font-semibold text-foreground">
                    Saved Addresses
                  </h3>
                  <p className="text-xs text-muted-foreground">
                    Update, add, or remove addresses while in editing mode.
                  </p>
                </div>
                {editing ? (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={addAddress}
                  >
                    <Home className="h-4 w-4" aria-hidden="true" />
                    <span>Add Address</span>
                  </Button>
                ) : null}
              </div>

              <div className="space-y-4">
                {(editing ? draft.addresses : profile.addresses).map(
                  (address, index) => (
                    <AddressCard
                      key={`${address.line1 || "address"}-${index}`}
                      address={address}
                      index={index}
                      onChange={handleAddressChange}
                      onRemove={() => removeAddress(index)}
                      readOnly={!editing}
                      canRemove={
                        editing &&
                        (editing
                          ? draft.addresses.length > 1
                          : profile.addresses.length > 1)
                      }
                    />
                  )
                )}
              </div>
            </TabsContent>

            <TabsContent value="account" className="mt-5 space-y-4">
              <div className="grid gap-4 md:grid-cols-2">
                <div className="rounded-md border border-border bg-surface-subtle/50 p-4">
                  <div className="mb-2.5 flex items-center gap-2">
                    <Users className="h-4 w-4 text-primary" aria-hidden="true" />
                    <h4 className="text-sm font-semibold text-foreground">
                      Assigned Roles
                    </h4>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {roleList.length > 0 ? (
                      roleList.map((role) => (
                        <Badge key={role} variant="default">
                          <ShieldCheck className="h-3.5 w-3.5" aria-hidden="true" />
                          <span>{role}</span>
                        </Badge>
                      ))
                    ) : (
                      <Badge variant="default">{authRole || "CITIZEN"}</Badge>
                    )}
                  </div>
                </div>

                <div className="rounded-md border border-border bg-surface-subtle/50 p-4">
                  <div className="mb-2.5 flex items-center gap-2">
                    <CheckCircle2
                      className="h-4 w-4 text-primary"
                      aria-hidden="true"
                    />
                    <h4 className="text-sm font-semibold text-foreground">
                      Account Status
                    </h4>
                  </div>
                  <Badge variant={profile.active ? "success" : "destructive"}>
                    {profile.active ? "Active" : "Inactive"}
                  </Badge>
                </div>
              </div>

              <Separator />

              <div className="rounded-md border border-border bg-surface-subtle/40 p-4">
                <div className="flex items-start gap-2.5">
                  <ShieldCheck
                    className="mt-0.5 h-4 w-4 shrink-0 text-primary"
                    aria-hidden="true"
                  />
                  <div className="space-y-1">
                    <h4 className="text-sm font-semibold text-foreground">
                      Profile Scope
                    </h4>
                    <p className="text-xs leading-5 text-muted-foreground">
                      Supports updating first name, middle name, last name,
                      mobile number, and saved postal addresses via the account
                      profile endpoint.
                    </p>
                  </div>
                </div>
              </div>
            </TabsContent>
          </Tabs>
        </SectionPanel>
      </div>
    </PageContainer>
  );
}
