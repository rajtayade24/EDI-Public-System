package com.projects.complaintManagementSystem.dto.response.complaint;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComplaintDetailResponseDto {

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
    private List<ComplaintTimelineItemDto> timeline;
    private List<ComplaintCommentResponseDto> comments;
    private List<ComplaintAssignmentResponseDto> assignments;

    private OfficerAIResponse officerAi;
    private AIAnalysisResponseDto aiAnalysis;
    private EscalationResponseDto escalation;
    private FeedbackResponseDto feedback;

    private boolean overdue;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime assignedAt;
    private LocalDateTime dueAt;
}
