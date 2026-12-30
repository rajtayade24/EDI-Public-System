package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.dashboard.CrossDepartmentAnalyticsResponseDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.OfficerComplaintItemListDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.SuperAdminDashboardSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface SuperAdminDashboardService {
    SuperAdminDashboardSummaryResponse getSummary();

    CrossDepartmentAnalyticsResponseDto getCrossDepartmentAnalytics(LocalDateTime from, LocalDateTime to);

    List<OfficerComplaintItemListDto> getRecentComplaints();

    List<MonthlyCountDto> getTrend(int months);
}