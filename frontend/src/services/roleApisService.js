import { extractError } from "@/utils/extractError";
import { api } from "@/services/api";

export const getComplaintByIdForRole = async (id, role) => {
  const roleApiMap = {
    CITIZEN: `/citizen/complaints/${id}`,
    OFFICER: `/officer/complaints/${id}`,
    DEPARTMENT_ADMIN:  `/admin/complaints/${id}`,
    SUPER_ADMIN: `/super-admin/complaints/${id}`,
  }
  try {
    const res = await api.get(roleApiMap[role]);
    return res.data;
  } catch (err) {
    throw extractError(err, "login failed");
  }
}

export const getAllComplaintsForRole = async ( role) => {
  const roleApiMap = {
    OFFICER: `/officer/complaints`,
    DEPARTMENT_ADMIN:  `/admin/complaints`,
    SUPER_ADMIN: `/super-admin/complaints`,
  }
  try {
    const res = await api.get(roleApiMap[role]);
    return res.data;
  } catch (err) {
    throw extractError(err, "login failed");
  }
}