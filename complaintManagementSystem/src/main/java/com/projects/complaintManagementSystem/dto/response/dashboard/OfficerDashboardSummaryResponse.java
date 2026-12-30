package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerDashboardSummaryResponse {
    private Long totalAssigned;
    private Long activeAssignments;
    private Long pendingAssignments;
    private Long acceptedAssignments;
    private Long rejectedAssignments;
    private Long completedAssignments;
    private Long overdueAssignments;
    private Long dueTodayAssignments;

    private Double acceptanceRate;
    private Double completionRate;
    private Double averageAcceptanceHours;
    private Double averageResolutionHours;

    private Double averageFeedbackRating;
    private Long feedbackCount;

    private LocalDateTime lastAssignmentAt;

    private List<NameCountDto> assignmentsByStatus;
    private List<NameCountDto> complaintsByPriority;
    private List<NameCountDto> complaintsByCategory;

    private List<OfficerAssignedComplaintDto> recentAssignments;
    private List<MonthlyCountDto> monthlyTrend;
}