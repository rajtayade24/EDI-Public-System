import { extractError } from "@/utils/extractError";
import { api } from "./api";

export const getMyDepartmentOfficers = async (filter = {}) => {
  const params = {};

  if (filter.search) params.search = filter.search;
  if (filter.accountStatus) params.accountStatus = filter.accountStatus;
  if (filter.page !== undefined) params.page = filter.page;
  if (filter.size !== undefined) params.size = filter.size;
  if (filter.sortBy) params.sortBy = filter.sortBy;
  if (filter.sortDir) params.sortDir = filter.sortDir;

  try {
    const res = await api.get("/admin/officers/my-department", { params });
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching officers");
  }
};

export const getAllOfficers = async (filter = {}) => {
  const params = {};

  if (filter.search) params.search = filter.search;
  if (filter.accountStatus) params.accountStatus = filter.accountStatus;
  if (filter.page !== undefined) params.page = filter.page;
  if (filter.size !== undefined) params.size = filter.size;
  if (filter.sortBy) params.sortBy = filter.sortBy;
  if (filter.sortDir) params.sortDir = filter.sortDir;

  try {
    const res = await api.get("/super-admin/officers", { params });
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching officers");
  }
};