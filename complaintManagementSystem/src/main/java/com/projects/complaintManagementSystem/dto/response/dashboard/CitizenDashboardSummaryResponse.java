package com.projects.complaintManagementSystem.dto.response.dashboard;

import com.projects.complaintManagementSystem.dto.response.complaint.listItem.ComplaintListItemDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitizenDashboardSummaryResponse {
    private Long totalComplaints;
    private Long pendingComplaints;
    private Long inProgressComplaints;
    private Long resolvedComplaints;
    private Long rejectedComplaints;

    private Long highPriorityComplaints;
    private Long mediumPriorityComplaints;
    private Long lowPriorityComplaints;

    private Double averageResolutionHours;
    private Double averageFeedbackRating;
    private Long feedbackCount;

    private LocalDateTime lastComplaintAt;

    private List<NameCountDto> complaintsByCategory;
    private List<NameCountDto> complaintsByStatus;
    private List<NameCountDto> complaintsByPriority;

    private List<ComplaintListItemDto> recentComplaints;
    private List<MonthlyCountDto> monthlyTrend;
}