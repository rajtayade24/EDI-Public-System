package com.projects.complaintManagementSystem.dto.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintPageSummaryResponse {
    Long totalComplaints;
    Long openComplaints;
    Long resolveComplaints;
}

