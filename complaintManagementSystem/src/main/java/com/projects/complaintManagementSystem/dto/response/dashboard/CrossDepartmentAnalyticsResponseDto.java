package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrossDepartmentAnalyticsResponseDto {

    private LocalDateTime fromDate;
    private LocalDateTime toDate;
    private LocalDateTime generatedAt;

    private long totalDepartments;
    private long totalComplaints;
    private long totalResolved;
    private long totalEscalations;
    private double overallResolutionRatePercent;
    private Double overallAverageResolutionHours;

    private List<DepartmentAnalyticsItemDto> departments;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentAnalyticsItemDto {
        private Long departmentId;
        private String departmentName;
        private long totalComplaints;
        private long pendingComplaints;
        private long underReviewComplaints;
        private long inProgressComplaints;
        private long resolvedComplaints;
        private long rejectedComplaints;
        private double resolutionRatePercent;
        private long activeOfficers;
        private long totalEscalations;
        private long overdueAssignments;
        private Double averageResolutionHours;
        private Double averageFeedbackRating;
        private long feedbackCount;
    }
}
