import { extractError } from "@/utils/extractError";
import { api } from "./api";

export const getAllDepartments = async () => {
  try {
    const res = await api.get("/super-admin/departments");
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching departments");
  }
};

export const getDepartmentById = async (id) => {
  try {
    const res = await api.get(`/super-admin/departments/${id}`);
    return res.data;
  } catch (err) {
    throw extractError(err, "fetching department error with id: ", id);
  }
};