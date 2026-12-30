package com.projects.complaintManagementSystem.mapper;

import com.projects.complaintManagementSystem.dto.response.ComplaintTrackingResponse;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenTimelineEventDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintDetailResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintTimelineItemDto;
import com.projects.complaintManagementSystem.dto.response.complaint.DepartmentAdminComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.OfficerComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.SuperAdminComplaintResponse;
import com.projects.complaintManagementSystem.entity.AIAnalysis;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.ComplaintComment;
import com.projects.complaintManagementSystem.entity.ComplaintFile;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class ComplaintDomainMapper {

    private final ComplaintSubResourceMapper subResourceMapper;

    public CitizenComplaintResponse toCitizenResponse(Complaint complaint) {
        ComplaintStatusHistory latestHistory = findLatestHistory(complaint);
        String imageUrl = getPrimaryImageUrl(complaint);

        return CitizenComplaintResponse.builder()
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .ocrText(complaint.getOcrText())
                .department(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .locationHint(complaint.getLocationHint())
                .imageUrl(imageUrl != null ? imageUrl : "")
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .statusHistory(latestHistory != null ? subResourceMapper.toStatusHistoryResponse(latestHistory) : null)
                .build();
    }

    public OfficerComplaintResponse toOfficerResponse(
            Complaint complaint,
            ComplaintAssignment assignment,
            AIAnalysis analysis
    ) {
        ComplaintStatusHistory latestHistory = findLatestHistory(complaint);
        LocalDateTime dueAt = assignment != null ? assignment.getDueAt() : null;

        return OfficerComplaintResponse.builder()
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .ocrText(complaint.getOcrText())
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .citizen(subResourceMapper.toUserPublicSummary(complaint.getUser()))
                .imageUrl(getPrimaryImageUrl(complaint))
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .locationHint(complaint.getLocationHint())
                .departmentName(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                .aiResponse(subResourceMapper.toOfficerAiResponseDto(analysis))
                .statusHistory(latestHistory != null ? subResourceMapper.toStatusHistoryResponse(latestHistory) : null)
                .overdue(isOverdue(complaint, dueAt))
                .createdAt(complaint.getCreatedAt())
                .assignedAt(assignment != null ? assignment.getAssignedAt() : null)
                .updatedAt(complaint.getUpdatedAt())
                .dueAt(dueAt)
                .build();
    }

    public DepartmentAdminComplaintResponse toDepartmentAdminResponse(
            Complaint complaint,
            ComplaintAssignment assignment,
            AIAnalysis analysis
    ) {
        ComplaintStatusHistory latestHistory = findLatestHistory(complaint);
        LocalDateTime dueAt = assignment != null ? assignment.getDueAt() : null;

        return DepartmentAdminComplaintResponse.builder()
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .ocrText(complaint.getOcrText())
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .citizen(subResourceMapper.toUserPublicSummary(complaint.getUser()))
                .officer(assignment != null ? subResourceMapper.toUserPublicSummary(assignment.getOfficer()) : null)
                .department(subResourceMapper.toDepartmentSummary(complaint.getDepartment()))
                .imageUrl(getPrimaryImageUrl(complaint))
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .locationHint(complaint.getLocationHint())
                .aiAnalysis(subResourceMapper.toAdminAiResponseDto(analysis))
                .statusHistory(latestHistory != null ? subResourceMapper.toStatusHistoryResponse(latestHistory) : null)
                .overdue(isOverdue(complaint, dueAt))
                .createdAt(complaint.getCreatedAt())
                .assignedAt(assignment != null ? assignment.getAssignedAt() : null)
                .updatedAt(complaint.getUpdatedAt())
                .dueAt(dueAt)
                .build();
    }

    public SuperAdminComplaintResponse toSuperAdminResponse(
            Complaint complaint,
            ComplaintAssignment assignment,
            AIAnalysis analysis
    ) {
        List<ComplaintStatusHistoryResponse> historyDtos = getSortedHistories(complaint)
                .stream()
                .map(subResourceMapper::toStatusHistoryResponse)
                .toList();

        List<ComplaintFileResponseDto> fileDtos = complaint.getComplaintFiles() == null
                ? List.of()
                : complaint.getComplaintFiles().stream()
                .map(subResourceMapper::toComplaintFileDto)
                .toList();

        List<ComplaintAssignmentResponseDto> assignmentDtos = complaint.getAssignments() == null
                ? List.of()
                : complaint.getAssignments().stream()
                .map(subResourceMapper::toAssignmentResponseDto)
                .toList();

        LocalDateTime dueAt = assignment != null ? assignment.getDueAt() : null;

        return SuperAdminComplaintResponse.builder()
                .id(complaint.getId())
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .ocrText(complaint.getOcrText())
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .department(subResourceMapper.toDepartmentSummary(complaint.getDepartment()))
                .citizen(subResourceMapper.toUserPublicSummary(complaint.getUser()))
                .officer(assignment != null ? subResourceMapper.toUserPublicSummary(assignment.getOfficer()) : null)
                .imageUrl(getPrimaryImageUrl(complaint))
                .complaintFiles(fileDtos)
                .statusHistory(historyDtos)
                .assignments(assignmentDtos)
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .locationHint(complaint.getLocationHint())
                .assignedAt(assignment != null ? assignment.getAssignedAt() : complaint.getCreatedAt())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .aiAnalysis(subResourceMapper.toAdminAiResponseDto(analysis))
                .dueAt(dueAt)
                .overdue(isOverdue(complaint, dueAt))
                .build();
    }

    public ComplaintTrackingResponse toTrackingResponse(Complaint complaint) {
        List<ComplaintStatusHistoryResponse> history = getSortedHistories(complaint)
                .stream()
                .map(subResourceMapper::toStatusHistoryResponse)
                .toList();

        ComplaintStatusHistoryResponse latest = history.isEmpty() ? null : history.get(history.size() - 1);

        return ComplaintTrackingResponse.builder()
                .complaintId(complaint.getComplaintId())
                .currentStatus(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .statusHistory(latest)
                .history(history)
                .build();
    }

    public ComplaintDetailResponseDto toDetailResponseForRole(
            Complaint complaint,
            RoleType viewerRole,
            ComplaintAssignment activeAssignment,
            AIAnalysis analysis
    ) {
        List<ComplaintTimelineItemDto> timeline = getSortedHistories(complaint)
                .stream()
                .map(subResourceMapper::toTimelineItemDto)
                .toList();

        List<ComplaintFileResponseDto> fileDtos = complaint.getComplaintFiles() == null
                ? List.of()
                : complaint.getComplaintFiles().stream()
                .map(subResourceMapper::toComplaintFileDto)
                .toList();

        boolean includeInternalStaffFields = viewerRole == RoleType.OFFICER
                || viewerRole == RoleType.DEPARTMENT_ADMIN
                || viewerRole == RoleType.SUPER_ADMIN;

        boolean includeAdminFraudAndAi = viewerRole == RoleType.DEPARTMENT_ADMIN
                || viewerRole == RoleType.SUPER_ADMIN;

        List<ComplaintCommentResponseDto> comments = complaint.getComments() == null
                ? List.of()
                : complaint.getComments().stream()
                .filter(c -> includeInternalStaffFields || c.isVisibleToCitizen())
                .sorted(Comparator.comparing(
                        ComplaintComment::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .map(subResourceMapper::toCommentResponseDto)
                .toList();

        LocalDateTime dueAt = activeAssignment != null ? activeAssignment.getDueAt() : null;

        ComplaintDetailResponseDto.ComplaintDetailResponseDtoBuilder builder = ComplaintDetailResponseDto.builder()
                .id(viewerRole == RoleType.SUPER_ADMIN ? complaint.getId() : null)
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .ocrText(complaint.getOcrText())
                .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                .priority(complaint.getPriority() != null ? complaint.getPriority().name() : null)
                .status(complaint.getStatus() != null ? complaint.getStatus().name() : null)
                .imageUrl(getPrimaryImageUrl(complaint))
                .latitude(complaint.getLatitude())
                .longitude(complaint.getLongitude())
                .locationHint(complaint.getLocationHint())
                .department(subResourceMapper.toDepartmentSummary(complaint.getDepartment()))
                .complaintFiles(fileDtos)
                .timeline(timeline)
                .comments(comments)
                .feedback(subResourceMapper.toFeedbackResponseDto(complaint.getFeedback()))
                .overdue(isOverdue(complaint, dueAt))
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt());

        if (includeInternalStaffFields) {
            builder.citizen(subResourceMapper.toUserPublicSummary(complaint.getUser()))
                    .officer(activeAssignment != null
                            ? subResourceMapper.toUserPublicSummary(activeAssignment.getOfficer())
                            : null)
                    .assignedAt(activeAssignment != null ? activeAssignment.getAssignedAt() : null)
                    .dueAt(dueAt)
                    .escalation(subResourceMapper.toEscalationResponseDto(complaint.getEscalation()))
                    .assignments(complaint.getAssignments() == null
                            ? List.of()
                            : complaint.getAssignments().stream()
                            .map(subResourceMapper::toAssignmentResponseDto)
                            .toList());
        }

        if (viewerRole == RoleType.OFFICER) {
            builder.officerAi(subResourceMapper.toOfficerAiResponseDto(analysis));
        }

        if (includeAdminFraudAndAi) {
            builder.aiAnalysis(subResourceMapper.toAdminAiResponseDto(analysis));
        }

        return builder.build();
    }

    public List<CitizenTimelineEventDto> toCitizenTimelineEvents(
            List<ComplaintStatusHistory> histories,
            List<ComplaintComment> comments
    ) {
        List<CitizenTimelineEventDto> events = new ArrayList<>();

        if (histories != null) {
            for (ComplaintStatusHistory history : histories) {
                CitizenTimelineEventDto item = subResourceMapper.toCitizenTimelineEvent(history);
                if (item != null) {
                    events.add(item);
                }
            }
        }

        if (comments != null) {
            for (ComplaintComment comment : comments) {
                if (comment != null && comment.isVisibleToCitizen()) {
                    CitizenTimelineEventDto item = subResourceMapper.toCitizenTimelineEvent(comment);
                    if (item != null) {
                        events.add(item);
                    }
                }
            }
        }

        events.sort(Comparator.comparing(
                CitizenTimelineEventDto::getTimestamp,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));
        return events;
    }

    private ComplaintStatusHistory findLatestHistory(Complaint complaint) {
        if (complaint.getStatusHistory() == null || complaint.getStatusHistory().isEmpty()) {
            return null;
        }
        return complaint.getStatusHistory().stream()
                .filter(Objects::nonNull)
                .max(Comparator.comparing(
                        ComplaintStatusHistory::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private List<ComplaintStatusHistory> getSortedHistories(Complaint complaint) {
        if (complaint.getStatusHistory() == null || complaint.getStatusHistory().isEmpty()) {
            return List.of();
        }
        return complaint.getStatusHistory().stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(
                        ComplaintStatusHistory::getCreatedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    private String getPrimaryImageUrl(Complaint complaint) {
        if (complaint.getComplaintFiles() == null || complaint.getComplaintFiles().isEmpty()) {
            return null;
        }
        ComplaintFile first = complaint.getComplaintFiles().get(0);
        return first != null ? first.getUrl() : null;
    }

    private boolean isOverdue(Complaint complaint, LocalDateTime dueAt) {
        if (dueAt == null || complaint.getStatus() == null) {
            return false;
        }
        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            return false;
        }
        return LocalDateTime.now().isAfter(dueAt);
    }
}
