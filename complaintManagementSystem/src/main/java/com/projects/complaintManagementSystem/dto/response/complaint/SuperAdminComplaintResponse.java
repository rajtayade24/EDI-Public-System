package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuperAdminComplaintResponse {
    private Long id;
    private String complaintId;
    private String title;
    private String description;
    private String ocrText;

    private String category;
    private String priority;
    private String status;

    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private String locationHint;

    private DepartmentSummaryResponseDto department;
    private UserPublicResponseDto citizen;
    private UserPublicResponseDto officer;

    private List<ComplaintFileResponseDto> complaintFiles;

    private List<ComplaintStatusHistoryResponse> statusHistory;
    private List<ComplaintTransferHistoryResponseDto> transferHistory;
    private List<ComplaintAssignmentResponseDto> assignments;
//    List<ComplaintAttachmentResponseDto> attachments;
//    List<ComplaintCommentResponseDto> comments,
//    List<ComplaintNotificationResponseDto> notifications,
//    List<ComplaintTransferHistoryResponseDto> transferHistory,

    private AIAnalysisResponseDto aiAnalysis;

    private boolean overdue;
    private boolean primaryDepartmentMatch;
    private boolean categoryMatch;

    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime updatedAt;
    private LocalDateTime dueAt;

}