package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.AssignComplaintRequest;
import com.projects.complaintManagementSystem.dto.request.BulkAssignRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.BulkAssignResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;

import java.util.List;

public interface ComplaintAssignmentService {

    ComplaintAssignmentResponseDto getAssignmentByComplaintId(Long complaintId);

    List<ComplaintAssignmentResponseDto> getAllAssignments();

    void deleteAssignment(Long id);

    ComplaintAssignmentResponseDto assignComplaintManually(String complaintId, AssignComplaintRequest request);

    BulkAssignResponseDto bulkAssign(BulkAssignRequest request);
}