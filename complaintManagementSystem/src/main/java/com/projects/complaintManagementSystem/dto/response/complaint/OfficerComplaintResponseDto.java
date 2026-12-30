package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;

import java.time.LocalDateTime;
import java.util.List;

public record OfficerComplaintResponseDto(
        Long id,
        String complaintId,
        String title,
        String description,
        String ocrText,
        String status,
        String priority,
        String category,
        Double latitude,
        Double longitude,
        String locationHint,
        DepartmentSummaryResponseDto department,
        UserPublicResponseDto user,

        List<ComplaintFileResponseDto> complaintFiles,
        List<ComplaintStatusHistoryResponse> statusHistory,

//        List<ComplaintAttachmentResponseDto> attachments,
//        List<ComplaintCommentResponseDto> comments,
        List<ComplaintAssignmentResponseDto> assignments,
        AIAnalysisResponseDto aiAnalysis,
//        EscalationResponseDto escalation,
        FeedbackResponseDto feedback,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
