package com.projects.complaintManagementSystem.dto.response;

import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintTrackingResponse {
    private String complaintId;
    private String currentStatus;
    private ComplaintStatusHistoryResponse statusHistory;
    private List<ComplaintStatusHistoryResponse> history;
}