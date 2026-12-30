package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerWorkloadSummaryDto {

    private Long officerId;
    private String officerName;
    private String departmentName;

    private long totalAssigned;
    private long activeAssignments;
    private long pendingAssignments;
    private long acceptedAssignments;
    private long completedAssignments;
    private long rejectedAssignments;
    private long overdueAssignments;
    private long dueTodayAssignments;

    private Double averageResolutionHours;
    private LocalDateTime lastAssignmentAt;
}
