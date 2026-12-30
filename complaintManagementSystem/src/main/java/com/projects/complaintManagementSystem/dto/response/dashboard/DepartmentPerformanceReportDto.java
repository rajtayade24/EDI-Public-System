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
public class DepartmentPerformanceReportDto {

    private Long departmentId;
    private String departmentName;
    private LocalDateTime fromDate;
    private LocalDateTime toDate;
    private LocalDateTime generatedAt;

    private long totalComplaints;
    private long pendingComplaints;
    private long underReviewComplaints;
    private long inProgressComplaints;
    private long resolvedComplaints;
    private long rejectedComplaints;

    private double resolutionRatePercent;
    private long overdueAssignments;
    private double overdueRatePercent;
    private Double averageResolutionHours;

    private Double averageFeedbackRating;
    private long feedbackCount;

    private long totalOfficers;
    private long activeOfficers;

    private List<OfficerWorkloadDto> officerWorkloads;
    private List<NameCountDto> complaintsByCategory;
    private List<NameCountDto> complaintsByPriority;
}
