import api from "./api";

export const submitFeedback = async (data) => {
  const response = await api.post("/feedback", data);
  return response.data;
};

export const getFeedbackByComplaint = async (complaintId) => {
  const response = await api.get(`/feedback/complaint/${complaintId}`);
  return response.data;
};

export const getAllFeedback = async () => {
  const response = await api.get("/feedback");
  return response.data;
};