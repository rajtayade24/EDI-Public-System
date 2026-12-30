import { extractError } from "@/utils/extractError";
import { api } from "./api";

export const downloadComplaintPdf = async (complaintId) => {
  try {
    const res = await api.get(`/reports/complaints/${complaintId}`, {
      responseType: "blob",
    });
    const blob = new Blob([res.data], { type: "application/pdf" });
    const url = window.URL.createObjectURL(blob);

    const link = document.createElement("a");
    link.href = url;
    link.setAttribute("download", `complaint-${complaintId}.pdf`);
    document.body.appendChild(link);
    link.click();
    link.remove();
  } catch (err) {
    throw new Error(extractError(err));
  }

};
