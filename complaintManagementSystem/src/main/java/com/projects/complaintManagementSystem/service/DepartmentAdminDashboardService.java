package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentAdminDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.DepartmentComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentPerformanceReportDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;

import java.time.LocalDateTime;
import java.util.List;

public interface DepartmentAdminDashboardService {

    DepartmentAdminDashboardSummaryResponse getSummary();

    DepartmentPerformanceReportDto getPerformanceReport(Long departmentId, LocalDateTime from, LocalDateTime to);

    List<DepartmentComplaintListItemDto> getRecentComplaints();

    List<MonthlyCountDto> getTrend(int months);
}