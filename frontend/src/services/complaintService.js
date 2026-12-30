import { api } from "@/services/api";
import { extractError } from "@/utils/extractError";

export const retrainModels = async () => {
  try {
    const res = await api.post("/complaints/train");
    return res.data;
  } catch (err) {
    throw extractError(err, "err retraining models")
  }
};

export const analyzeComplaint = async (data) => {
  try {
    const formData = new FormData();

    formData.append("complaint_text", data.complaintText);
    formData.append("category", data.category);
    formData.append("location_hint", data.locationHint);

    if (data.latitude) formData.append("latitude", data.latitude);
    if (data.longitude) formData.append("longitude", data.longitude);

    if (data.image) {
      formData.append("image", data.image);
    }

    const res = await api.post("/complaints/analyze", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });

    return res.data;
  } catch (err) {
    throw extractError(err, "err analyzing complaint");
  }
};

export const getComplaintSummary = async () => {
  try {
    const res = await api.get(`/citizen/dashboard/mini-summary`);
    return res.data;
  } catch (err) {
    throw extractError(err, "Feching complaint error")
  }
};

export const getComplaintById = async (id) => {
  try {
    const res = await api.get(`/complaints/${id}`);
    return res.data;
  } catch (err) {
    throw extractError(err, "Feching complaint err")
  }
};
export const deleteComplaintByComplaintId = async (id) => {
  try {
    const res = await api.delete(`/complaints/${id}`);
    return res.data;
  } catch (err) {
    throw extractError(err, "delete complaint error");
  }
};

export const getComplaintByComplaintId = async (complaintId) => {
  try {
    const res = await api.get(`/complaints/complaint/${complaintId}`);
    return res.data;
  } catch (err) {
    throw extractError(err, "Feching complaint err")
  }
};

export const getMyComplaints = async () => {
  try {
    const res = await api.get("/complaints/my");
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching my complaints error")
  }
};


export const getComplaintTrackingDetails = async (complaintId) => {
  const res = await api.get(`/citizen/complaints/${complaintId}/track`);
  return res.data;
};

export const getAssignedToMeForRole = async (
  {
    search,
    priority,
    status,
    page = 0,
    size = 10,
    sortBy = "assignedAt",
    sortDir = "desc",
    assignmentStatus,
  } = {},
  role
) => {
  try {
    const normalizedRole = (role || "").toUpperCase();

    const roleApiMap = {
      OFFICER: `/officer/complaints/assigned-to-me`,
      DEPARTMENT_ADMIN: `/admin/complaints/assigned-to-me`,
      SUPER_ADMIN: `/super-admin/complaints/assigned-to-me`,
    };

    const endpoint = roleApiMap[normalizedRole];

    if (!endpoint) {
      throw new Error(`Unsupported role: ${role}`);
    }

    const params = {
      page,
      size,
      sortBy,
      sortDir,
    };

    if (search?.trim()) params.search = search.trim();
    if (priority) params.priority = priority;
    if (status) params.status = status;
    if (assignmentStatus) params.assignmentStatus = assignmentStatus;

    const res = await api.get(endpoint, { params });
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching assigned complaints error");
  }
};


export const updateComplaintStatusRequest = async (complaintId, payload) => {
  try {
    const isFormData = payload instanceof FormData;

    const res = await api.post(
      `/officer/complaints/${complaintId}/status`,
      payload,
      isFormData
        ? { headers: { "Content-Type": "multipart/form-data" } }
        : {}
    );

    return res.data;
  } catch (err) {
    throw extractError(err, "updating complaint status error");
  }
};
export const getDepartmentComplaints = async (filter = {}) => {
  const params = {};

  if (filter.page !== undefined) params.page = filter.page;
  if (filter.size !== undefined) params.size = filter.size;
  if (filter.sortBy) params.sortBy = filter.sortBy;
  if (filter.sortDir) params.sortDir = filter.sortDir;
  if (filter.search) params.search = filter.search;
  if (filter.status) params.status = filter.status;
  if (filter.priority) params.priority = filter.priority;

  try {
    const res = await api.get("/admin/complaints/my-department", {
      params,
    });
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching department complaints");
  }
};

export const getAllComplaints = async (filter = {}) => {
  const params = {};

  if (filter.search) params.search = filter.search;
  if (filter.priority) params.priority = filter.priority;
  if (filter.status) params.status = filter.status;
  if (filter.assignmentStatus) params.assignmentStatus = filter.assignmentStatus;
  if (filter.page !== undefined) params.page = filter.page;
  if (filter.size !== undefined) params.size = filter.size;
  if (filter.sortBy) params.sortBy = filter.sortBy;
  if (filter.sortDir) params.sortDir = filter.sortDir;

  try {
    const res = await api.get("/super-admin/complaints", { params });
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching all complaints");
  }
};
