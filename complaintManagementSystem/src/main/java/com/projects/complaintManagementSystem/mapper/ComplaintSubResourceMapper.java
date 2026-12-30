package com.projects.complaintManagementSystem.mapper;

import com.projects.complaintManagementSystem.dto.request.ComplaintAttachmentMetadataDto;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.AIAnalysisResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenTimelineEventDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintTimelineItemDto;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.OfficerAIResponse;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import com.projects.complaintManagementSystem.entity.AIAnalysis;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.ComplaintComment;
import com.projects.complaintManagementSystem.entity.ComplaintFile;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.Escalation;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.RoleType;
import org.springframework.stereotype.Component;

@Component
public class ComplaintSubResourceMapper {

    public UserPublicResponseDto toUserPublicSummary(User user) {
        if (user == null) {
            return null;
        }
        String first = user.getFirstName() != null ? user.getFirstName().trim() : "";
        String last = user.getLastName() != null ? user.getLastName().trim() : "";
        String fullName = (first + " " + last).trim();
        return UserPublicResponseDto.builder()
                .id(user.getId())
                .name(fullName.isEmpty() ? null : fullName)
                .build();
    }

    public DepartmentSummaryResponseDto toDepartmentSummary(Department department) {
        if (department == null) {
            return null;
        }
        return DepartmentSummaryResponseDto.builder()
                .id(department.getId())
                .name(department.getName())
                .build();
    }

    public ComplaintFileResponseDto toComplaintFileDto(ComplaintFile file) {
        if (file == null) {
            return null;
        }
        return ComplaintFileResponseDto.builder()
                .url(file.getUrl())
                .publicId(file.getPublicId())
                .resourceType(file.getResourceType())
                .build();
    }

    public ComplaintAttachmentMetadataDto toAttachmentMetadataDto(ComplaintFile file) {
        if (file == null) {
            return null;
        }
        return ComplaintAttachmentMetadataDto.builder()
                .publicId(file.getPublicId())
                .url(file.getUrl())
                .resourceType(file.getResourceType())
                .build();
    }

    public ComplaintStatusHistoryResponse toStatusHistoryResponse(ComplaintStatusHistory history) {
        if (history == null) {
            return null;
        }
        return ComplaintStatusHistoryResponse.builder()
                .id(history.getId())
                .status(history.getStatus() != null ? history.getStatus().name() : null)
                .remarks(history.getRemarks())
                .imageUrl(history.getImageUrl())
                .imagePublicId(history.getImagePublicId())
                .resourceType(history.getResourceType())
                .updatedAt(history.getCreatedAt())
                .updatedBy(toUserPublicSummary(history.getUpdatedBy()))
                .build();
    }

    public ComplaintTimelineItemDto toTimelineItemDto(ComplaintStatusHistory history) {
        if (history == null) {
            return null;
        }
        return ComplaintTimelineItemDto.builder()
                .id(history.getId())
                .status(history.getStatus() != null ? history.getStatus().name() : null)
                .remarks(history.getRemarks())
                .imageUrl(history.getImageUrl())
                .imagePublicId(history.getImagePublicId())
                .resourceType(history.getResourceType())
                .updatedBy(toUserPublicSummary(history.getUpdatedBy()))
                .timestamp(history.getCreatedAt())
                .build();
    }

    public ComplaintCommentResponseDto toCommentResponseDto(ComplaintComment comment) {
        if (comment == null) {
            return null;
        }
        return ComplaintCommentResponseDto.builder()
                .id(comment.getId())
                .author(toUserPublicSummary(comment.getAuthor()))
                .message(comment.getMessage())
                .visibleToCitizen(comment.isVisibleToCitizen())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    public EscalationResponseDto toEscalationResponseDto(Escalation escalation) {
        if (escalation == null) {
            return null;
        }
        return EscalationResponseDto.builder()
                .id(escalation.getId())
                .level(escalation.getLevel() != null ? escalation.getLevel().name() : null)
                .escalatedTo(toUserPublicSummary(escalation.getEscalatedTo()))
                .reason(escalation.getReason())
                .createdAt(escalation.getCreatedAt())
                .build();
    }

    public FeedbackResponseDto toFeedbackResponseDto(Feedback feedback) {
        if (feedback == null) {
            return null;
        }
        UserPublicResponseDto userSummary = toUserPublicSummary(feedback.getUser());
        return FeedbackResponseDto.builder()
                .id(feedback.getId())
                .complaintId(feedback.getComplaint() != null ? feedback.getComplaint().getComplaintId() : null)
                .complaintTitle(feedback.getComplaint() != null ? feedback.getComplaint().getTitle() : null)
                .userId(userSummary != null ? userSummary.getId() : null)
                .userName(userSummary != null ? userSummary.getName() : null)
                .rating(feedback.getRating())
                .comment(feedback.getComment())
                .createdAt(feedback.getCreatedAt())
                .build();
    }

    public ComplaintAssignmentResponseDto toAssignmentResponseDto(ComplaintAssignment assignment) {
        if (assignment == null) {
            return null;
        }
        return ComplaintAssignmentResponseDto.builder()
                .id(assignment.getId())
                .complaintId(assignment.getComplaint() != null ? assignment.getComplaint().getComplaintId() : null)
                .complaintTitle(assignment.getComplaint() != null ? assignment.getComplaint().getTitle() : null)
                .officer(toUserPublicSummary(assignment.getOfficer()))
                .assignedBy(toUserPublicSummary(assignment.getAssignedBy()))
                .active(assignment.isActive())
                .assignmentType(assignment.getAssignmentType() != null ? assignment.getAssignmentType().name() : null)
                .assignmentStatus(assignment.getAssignmentStatus() != null ? assignment.getAssignmentStatus().name() : null)
                .routingReason(assignment.getRoutingReason())
                .remarks(assignment.getRemarks())
                .matchScore(assignment.getMatchScore())
                .updatedAt(assignment.getUpdatedAt())
                .assignedAt(assignment.getAssignedAt())
                .dueAt(assignment.getDueAt())
                .acceptedAt(assignment.getAcceptedAt())
                .closedAt(assignment.getClosedAt())
                .build();
    }

    public AIAnalysisResponseDto toAdminAiResponseDto(AIAnalysis analysis) {
        if (analysis == null) {
            return AIAnalysisResponseDto.builder().build();
        }
        return AIAnalysisResponseDto.builder()
                .predictedCategory(analysis.getPredictedCategory())
                .predictedPriority(analysis.getPredictedPriority())
                .sentimentScore(analysis.getSentimentScore())
                .imageVerified(analysis.getImageVerified())
                .confidenceScore(analysis.getConfidenceScore())
                .fraudScore(analysis.getFraudScore())
                .fraudLevel(analysis.getFraudLevel())
                .build();
    }

    public OfficerAIResponse toOfficerAiResponseDto(AIAnalysis analysis) {
        if (analysis == null) {
            return OfficerAIResponse.builder().build();
        }
        return OfficerAIResponse.builder()
                .predictedCategory(analysis.getPredictedCategory())
                .predictedPriority(analysis.getPredictedPriority())
                .sentimentScore(analysis.getSentimentScore())
                .build();
    }

    public CitizenTimelineEventDto toCitizenTimelineEvent(ComplaintStatusHistory history) {
        if (history == null) {
            return null;
        }
        return CitizenTimelineEventDto.builder()
                .eventType("STATUS_CHANGE")
                .status(history.getStatus() != null ? history.getStatus().name() : null)
                .message(history.getRemarks())
                .imageUrl(history.getImageUrl())
                .resourceType(history.getResourceType())
                .actorRole(resolvePublicActorRole(history.getUpdatedBy()))
                .timestamp(history.getCreatedAt())
                .build();
    }

    public CitizenTimelineEventDto toCitizenTimelineEvent(ComplaintComment comment) {
        if (comment == null || !comment.isVisibleToCitizen()) {
            return null;
        }
        return CitizenTimelineEventDto.builder()
                .eventType("COMMENT")
                .message(comment.getMessage())
                .actorRole(resolvePublicActorRole(comment.getAuthor()))
                .timestamp(comment.getCreatedAt())
                .build();
    }

    public String resolvePublicActorRole(User user) {
        if (user == null || user.getRole() == null) {
            return "SYSTEM";
        }
        return user.getRole() == RoleType.CITIZEN ? "CITIZEN" : "DEPARTMENT";
    }
}
