package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentAdminComplaintResponse {

    private String complaintId;
    private String title;
    private String description;
    private String ocrText;

    private String category;
    private String priority;
    private String status;

    DepartmentSummaryResponseDto department;
    UserPublicResponseDto citizen;
    UserPublicResponseDto officer;

    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private String locationHint;

    private boolean overdue;
    private boolean primaryDepartmentMatch;
    private boolean categoryMatch;

    private ComplaintStatusHistoryResponse statusHistory;

    private AIAnalysisResponseDto aiAnalysis;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime dueAt;

}
