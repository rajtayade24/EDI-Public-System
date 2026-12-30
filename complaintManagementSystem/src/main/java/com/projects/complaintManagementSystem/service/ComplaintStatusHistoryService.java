package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.ComplaintStatusHistoryRequestDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;

import java.util.List;

public interface ComplaintStatusHistoryService {

    ComplaintStatusHistoryResponse addStatusHistory(ComplaintStatusHistoryRequestDto request);

    List<ComplaintStatusHistoryResponse> getHistoryByComplaintId(String complaintId);

    List<ComplaintStatusHistoryResponse> getAllHistory();
}