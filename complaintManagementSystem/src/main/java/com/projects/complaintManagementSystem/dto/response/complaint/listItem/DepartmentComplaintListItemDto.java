package com.projects.complaintManagementSystem.dto.response.complaint.listItem;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentComplaintListItemDto {
    private String complaintId;
    private String title;
    private String status;
    private String priority;
    private String category;
    private String citizenName;
    private String officerName;
    private String locationHint;
    private String assignmentStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}