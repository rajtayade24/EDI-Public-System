package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerAssignedComplaintDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerWorkloadSummaryDto;

import java.util.List;

public interface OfficerDashboardService {
    OfficerDashboardSummaryResponse getSummary();
    OfficerWorkloadSummaryDto getWorkloadSummary();
    List<OfficerAssignedComplaintDto> getRecentAssignments();
    List<MonthlyCountDto> getTrend(int months);
}
