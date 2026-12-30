import { extractError } from "@/utils/extractError";
import { api } from "./api";

export const getUsers = async (filters = {}) => {
  try {
    const res = await api.get("/super-admin/users", {
      params: {
        search: filters.search,
        active: filters.active,
        page: filters.page ?? 0,
        size: filters.size ?? 10,
        sortBy: filters.sortBy ?? "createdAt",
        sortDir: filters.sortDir ?? "desc",
      },
    });

    return res.data;
  } catch (err) {
    throw new extractError(err || "Failed to fetch users");
  }
};