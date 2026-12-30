export const COMPLAINT_STATUS_META = {
  PENDING: {
    value: "PENDING",
    label: "Pending",
    badgeVariant: "warning",
    iconKey: "pending",
  },
  UNDER_REVIEW: {
    value: "UNDER_REVIEW",
    label: "Under Review",
    badgeVariant: "info",
    iconKey: "under_review",
  },
  IN_PROGRESS: {
    value: "IN_PROGRESS",
    label: "In Progress",
    badgeVariant: "info",
    iconKey: "in_progress",
  },
  RESOLVED: {
    value: "RESOLVED",
    label: "Resolved",
    badgeVariant: "success",
    iconKey: "resolved",
  },
  REJECTED: {
    value: "REJECTED",
    label: "Rejected",
    badgeVariant: "destructive",
    iconKey: "rejected",
  },
};

export const COMPLAINT_PRIORITY_META = {
  LOW: {
    value: "LOW",
    label: "Low",
    badgeVariant: "neutral",
    iconKey: "low",
  },
  MEDIUM: {
    value: "MEDIUM",
    label: "Medium",
    badgeVariant: "warning",
    iconKey: "medium",
  },
  HIGH: {
    value: "HIGH",
    label: "High",
    badgeVariant: "destructive",
    iconKey: "high",
  },
};

export const COMPLAINT_CATEGORY_META = {
  ROAD: {
    value: "ROAD",
    label: "Roads & Infrastructure",
  },
  GARBAGE: {
    value: "GARBAGE",
    label: "Garbage & Waste",
  },
  WATER: {
    value: "WATER",
    label: "Water Supply",
  },
  ELECTRICITY: {
    value: "ELECTRICITY",
    label: "Electricity",
  },
  SANITATION: {
    value: "SANITATION",
    label: "Sanitation",
  },
  OTHER: {
    value: "OTHER",
    label: "Other",
  },
};

export const COMPLAINT_STATUS_OPTIONS = Object.values(COMPLAINT_STATUS_META);
export const COMPLAINT_PRIORITY_OPTIONS = Object.values(COMPLAINT_PRIORITY_META);
export const COMPLAINT_CATEGORY_OPTIONS = Object.values(COMPLAINT_CATEGORY_META);

export function getStatusMeta(status) {
  const key = String(status || "").trim().toUpperCase();
  const matched = COMPLAINT_STATUS_META[key];
  if (matched) {
    return { ...matched, apiValue: status ?? matched.value };
  }
  return {
    value: status || "",
    apiValue: status || "",
    label: status ? String(status) : "Unknown",
    badgeVariant: "neutral",
    iconKey: "unknown",
  };
}

export function getPriorityMeta(priority) {
  const key = String(priority || "").trim().toUpperCase();
  const matched = COMPLAINT_PRIORITY_META[key];
  if (matched) {
    return { ...matched, apiValue: priority ?? matched.value };
  }
  return {
    value: priority || "",
    apiValue: priority || "",
    label: priority ? String(priority) : "Unspecified",
    badgeVariant: "neutral",
    iconKey: "unknown",
  };
}

export function getCategoryMeta(category) {
  const key = String(category || "").trim().toUpperCase();
  const matched = COMPLAINT_CATEGORY_META[key];
  if (matched) {
    return { ...matched, apiValue: category ?? matched.value };
  }
  return {
    value: category || "",
    apiValue: category || "",
    label: category ? String(category) : "Uncategorized",
  };
}

export function getCategoryLabel(category) {
  return getCategoryMeta(category).label;
}
