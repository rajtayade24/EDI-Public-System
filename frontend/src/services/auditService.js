import { extractError } from "@/utils/extractError";
import { api } from "./api";

export const getAllAuditLogs = async (filter = {}) => {
  const params = {
    page: filter.page ?? 0,
    size: filter.size ?? 10,
    actorEmail: filter.actorEmail,
    actionType: filter.actionType,
    entityName: filter.entityName,
    fromDate: filter.fromDate,
    toDate: filter.toDate,
  };

  try {
    const res = await api.get("/super-admin/logs", { params });
    return res.data;
  } catch (err) {
    console.log(extractError(err));
    throw extractError(err, "fetching all audit logs");
  }
};

export const getAuditLogById = async (id) => {
  try {
    const res = await api.get(`/super-admin/logs/${id}`);
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching audit log details");
  }
};

export const getAuditSummary = async () => {
  try {
    const res = await api.get("/super-admin/logs/summary");
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching audit summary");
  }
};

export const getDepartmentAuditLogs = async (filter = {}) => {
  const params = {
    page: filter.page ?? 0,
    size: filter.size ?? 10,
    actionType: filter.actionType,
    entityName: filter.entityName,
    fromDate: filter.fromDate,
    toDate: filter.toDate,
  };

  try {
    const res = await api.get("/admin/logs", { params });
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching department audit logs");
  }
};

export const getDepartmentAuditSummary = async () => {
  try {
    const res = await api.get("/admin/logs/summary");
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching department audit summary");
  }
};