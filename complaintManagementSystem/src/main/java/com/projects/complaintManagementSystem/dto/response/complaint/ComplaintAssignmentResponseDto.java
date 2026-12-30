package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintAssignmentResponseDto {
    Long id;
    String complaintId;
    String complaintTitle;
    UserPublicResponseDto officer;
    UserPublicResponseDto assignedBy;
    boolean active;
    String assignmentType;
    String assignmentStatus;
    Double matchScore;
    String routingReason;
    String remarks;
    LocalDateTime dueAt;
    LocalDateTime acceptedAt;
    LocalDateTime closedAt;
    LocalDateTime assignedAt;
    LocalDateTime updatedAt;
}