package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.ComplaintStatusHistoryRequestDto;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.service.ComplaintLifecycleService;
import com.projects.complaintManagementSystem.service.ComplaintStatusHistoryService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComplaintStatusHistoryServiceImpl implements ComplaintStatusHistoryService {

    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final UserService userService;
    private final ComplaintLifecycleService complaintLifecycleService;
    private final ComplaintSubResourceMapper complaintSubResourceMapper;

    @Override
    @Transactional
    public ComplaintStatusHistoryResponse addStatusHistory(ComplaintStatusHistoryRequestDto request) {
        ComplaintStatusUpdateRequest statusUpdate = ComplaintStatusUpdateRequest.builder()
                .status(request.getStatus())
                .remarks(request.getRemarks())
                .build();

        Complaint updatedComplaint = complaintLifecycleService.transitionStatusByComplaintDbId(
                request.getComplaintId(),
                statusUpdate
        );

        List<ComplaintStatusHistory> histories = complaintStatusHistoryRepository
                .findByComplaintIdOrderByCreatedAtDesc(updatedComplaint.getId());
        if (histories.isEmpty()) {
            return ComplaintStatusHistoryResponse.builder()
                    .status(updatedComplaint.getStatus() != null ? updatedComplaint.getStatus().name() : null)
                    .remarks(request.getRemarks())
                    .build();
        }
        return complaintSubResourceMapper.toStatusHistoryResponse(histories.get(0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintStatusHistoryResponse> getHistoryByComplaintId(String complaintId) {
        User currentUser = userService.getCurrentUser();
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        RoleType role = currentUser.getRole();
        boolean isSuperAdmin = role == RoleType.SUPER_ADMIN;
        boolean isOwner = complaint.getUser() != null
                && complaint.getUser().getId().equals(currentUser.getId());
        boolean isDepartmentAdmin = role == RoleType.DEPARTMENT_ADMIN
                && complaint.getDepartment() != null
                && currentUser.getDepartment() != null
                && complaint.getDepartment().getId().equals(currentUser.getDepartment().getId());
        boolean isAssignedOfficer = role == RoleType.OFFICER
                && complaintAssignmentRepository.findByComplaintIdAndOfficerId(complaint.getId(), currentUser.getId()).isPresent();

        if (!isSuperAdmin && !isOwner && !isDepartmentAdmin && !isAssignedOfficer) {
            throw new AccessDeniedException("You are not allowed to view this status history");
        }

        return complaintStatusHistoryRepository.findByComplaintIdOrderByCreatedAtDesc(complaint.getId())
                .stream()
                .map(complaintSubResourceMapper::toStatusHistoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintStatusHistoryResponse> getAllHistory() {
        return complaintStatusHistoryRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(complaintSubResourceMapper::toStatusHistoryResponse)
                .toList();
    }
}
