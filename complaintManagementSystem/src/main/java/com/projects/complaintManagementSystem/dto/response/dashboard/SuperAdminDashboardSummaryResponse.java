package com.projects.complaintManagementSystem.dto.response.dashboard;

import com.projects.complaintManagementSystem.dto.response.complaint.listItem.OfficerComplaintItemListDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SuperAdminDashboardSummaryResponse {
    private Long totalUsers;
    private Long totalCitizens;
    private Long totalOfficers;
    private Long totalDepartmentAdmins;
    private Long totalSuperAdmins;

    private Long totalDepartments;

    private Long totalComplaints;
    private Long pendingComplaints;
    private Long inProgressComplaints;
    private Long resolvedComplaints;
    private Long rejectedComplaints;

    private Long assignedComplaints;
    private Long unassignedComplaints;
    private Long overdueAssignments;
    private Long dueTodayAssignments;

    private Long totalEscalations;
    private Long totalFeedbacks;

    private Long aiAnalysedComplaints;
    private Long aiFlaggedComplaints;

    private Double averageResolutionHours;
    private Double averageFeedbackRating;
    private Double averageAiConfidence;

    private LocalDateTime lastComplaintAt;

    private List<NameCountDto> complaintsByStatus;
    private List<NameCountDto> complaintsByPriority;
    private List<NameCountDto> complaintsByCategory;
    private List<NameCountDto> complaintsByDepartment;

    private List<NameCountDto> usersByRole;
    private List<NameCountDto> usersByStatus;

    private List<TopDepartmentDto> topDepartments;
    private List<TopOfficerDto> topOfficers;

    private List<OfficerComplaintItemListDto> recentComplaints;
    private List<MonthlyCountDto> monthlyTrend;
}