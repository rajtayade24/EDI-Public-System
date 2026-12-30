import { api } from "./api";
import { handleRequest } from "./requestHandler";

export const searchComplaints = async ({
  q = "",
  page = 0,
  size = 10,
}) => {
  const params = new URLSearchParams();

  params.append("page", page);
  params.append("size", size);
  if (q) params.append("q", q);

  const { data } = await api.get(`/search/complaints?${params.toString()}`)
 console.log(data);
  return data;};