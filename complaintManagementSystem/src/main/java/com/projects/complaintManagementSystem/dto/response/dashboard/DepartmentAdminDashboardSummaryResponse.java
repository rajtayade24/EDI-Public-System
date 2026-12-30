package com.projects.complaintManagementSystem.dto.response.dashboard;

import com.projects.complaintManagementSystem.dto.response.complaint.listItem.DepartmentComplaintListItemDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DepartmentAdminDashboardSummaryResponse {
    private Long totalComplaints;
    private Long pendingComplaints;
    private Long inProgressComplaints;
    private Long resolvedComplaints;
    private Long rejectedComplaints;

    private Long totalOfficers;
    private Long activeOfficers;

    private Long assignedComplaints;
    private Long unassignedComplaints;

    private Long overdueAssignments;
    private Long dueTodayAssignments;

    private Double averageResolutionHours;
    private Double averageFeedbackRating;
    private Long feedbackCount;

    private LocalDateTime lastComplaintAt;

    private List<NameCountDto> complaintsByStatus;
    private List<NameCountDto> complaintsByPriority;
    private List<NameCountDto> complaintsByCategory;

    private List<OfficerWorkloadDto> topOfficers;
    private List<DepartmentComplaintListItemDto> recentComplaints;

    private List<MonthlyCountDto> monthlyTrend;
}