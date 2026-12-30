package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.ComplaintPageSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.ComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.CitizenDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;

import java.util.List;

public interface CitizenDashboardService {
    CitizenDashboardSummaryResponse getSummary();
    List<ComplaintListItemDto> getRecentComplaints();
    List<MonthlyCountDto> getTrend(int months);

    ComplaintPageSummaryResponse getComplaintSummary();
}
