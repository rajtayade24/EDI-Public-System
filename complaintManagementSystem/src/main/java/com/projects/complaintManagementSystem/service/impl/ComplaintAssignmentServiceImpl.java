package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.AssignComplaintRequest;
import com.projects.complaintManagementSystem.dto.request.BulkAssignRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.BulkAssignResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.*;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.ComplaintLifecycleService;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintAssignmentServiceImpl implements ComplaintAssignmentService {

    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final NotificationService notificationService;
    private final ComplaintLifecycleService complaintLifecycleService;
    private final ComplaintSubResourceMapper complaintSubResourceMapper;

    @Autowired(required = false)
    private PlatformTransactionManager transactionManager;


    @Override
    @Transactional(readOnly = true)
    public ComplaintAssignmentResponseDto getAssignmentByComplaintId(Long complaintId) {
        User currentUser = userService.getCurrentUser();
        ComplaintAssignment assignment = complaintAssignmentRepository.findByComplaint_Id(complaintId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        RoleType role = currentUser.getRole();
        boolean isSuperAdmin = role == RoleType.SUPER_ADMIN;
        boolean isAssignedOfficer = role == RoleType.OFFICER
                && assignment.getOfficer() != null
                && assignment.getOfficer().getId().equals(currentUser.getId());
        boolean isDepartmentAdmin = role == RoleType.DEPARTMENT_ADMIN
                && assignment.getComplaint() != null
                && assignment.getComplaint().getDepartment() != null
                && currentUser.getDepartment() != null
                && assignment.getComplaint().getDepartment().getId().equals(currentUser.getDepartment().getId());

        if (!isSuperAdmin && !isAssignedOfficer && !isDepartmentAdmin) {
            throw new AccessDeniedException("You are not allowed to view this assignment");
        }

        return toDto(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplaintAssignmentResponseDto> getAllAssignments() {
        return complaintAssignmentRepository.findAllByOrderByAssignedAtDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void deleteAssignment(Long id) {
        User currentUser = userService.getCurrentUser();
        ComplaintAssignment assignment = complaintAssignmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
            if (assignment.getComplaint() == null
                    || assignment.getComplaint().getDepartment() == null
                    || currentUser.getDepartment() == null
                    || !assignment.getComplaint().getDepartment().getId().equals(currentUser.getDepartment().getId())) {
                throw new AccessDeniedException("You can only delete assignments in your department");
            }
        } else if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Insufficient permissions to delete assignment");
        }

        complaintAssignmentRepository.delete(assignment);
    }

    @Override
    @Transactional
    public ComplaintAssignmentResponseDto assignComplaintManually(String complaintId, AssignComplaintRequest request) {
        User currentUser = userService.getCurrentUser();

        if (currentUser.getRole() != RoleType.DEPARTMENT_ADMIN && currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only department admin or super admin can assign complaints");
        }

        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));

        User officer = userRepository.findById(request.getOfficerId())
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));

        if (officer.getRole() != RoleType.OFFICER) {
            throw new IllegalArgumentException("Selected user is not an officer");
        }

        if (officer.getAccountStatusType() != AccountStatusType.ACTIVE) {
            throw new IllegalStateException("Cannot assign complaint to an inactive officer");
        }

        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException(
                    "Closed complaints cannot be assigned");
        }

        if (complaint.getDepartment() == null || officer.getDepartment() == null) {
            throw new BadRequestException("Department is missing for complaint or officer");
        }

        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN) {
            if (currentUser.getDepartment() == null) {
                throw new AccessDeniedException("Current admin is not associated with any department");
            }
            if (!currentUser.getDepartment().getId().equals(complaint.getDepartment().getId())) {
                throw new AccessDeniedException("You can assign only complaints of your department");
            }

            if (!currentUser.getDepartment().getId().equals(officer.getDepartment().getId())) {
                throw new AccessDeniedException("You can assign complaints only to officers of your department");
            }
        }

        if (currentUser.getRole() == RoleType.SUPER_ADMIN) {
            if (!complaint.getDepartment().getId().equals(officer.getDepartment().getId())) {
                throw new AccessDeniedException("Officer must belong to the same department as the complaint");
            }
        }

        // prevent duplicate active assignment to same officer
        complaintAssignmentRepository.findByComplaint_IdAndOfficer_IdAndActiveTrue(complaint.getId(), officer.getId())
                .ifPresent(a -> {
                    throw new IllegalStateException("Complaint already assigned to this officer");
                });

        AtomicReference<User> previousOfficerRef = new AtomicReference<>();
        // close previous active assignment if any
        complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(complaint.getId())
                .ifPresent(existing -> {

                    existing.setActive(false);
                    existing.setClosedAt(LocalDateTime.now());
                    existing.setAssignmentStatus(AssignmentStatusType.REASSIGNED);
                    complaintAssignmentRepository.save(existing);

                    previousOfficerRef.set(existing.getOfficer());
                    notificationService.createAndSendToOfficer(
                            existing.getOfficer(),
                            NotificationType.COMPLAINT_REASSIGNED,
                            "Complaint Reassigned",
                            "Complaint " + complaint.getComplaintId() + " has been reassigned to another officer.",
                            complaint.getComplaintId(),
                            Map.of(
                                    "complaintId", complaint.getComplaintId(),
                                    "status", complaint.getStatus().name(),
                                    "reassignedBy", currentUser.getId(),
                                    "newOfficerId", officer.getId()
                            )
                    );
                });

        ComplaintAssignment assignment = ComplaintAssignment.builder()
                .complaint(complaint)
                .officer(officer)
                .assignedBy(currentUser)
                .active(true)
                .assignmentType(AssignmentType.MANUAL)
                .assignmentStatus(AssignmentStatusType.PENDING)
                .remarks(request.getRemarks())
                .build();

        complaintAssignmentRepository.save(assignment);

        complaintLifecycleService.recordManualAssignmentLifecycle(
                complaint,
                currentUser,
                officer,
                previousOfficerRef.get(),
                request.getRemarks()
        );

        String departmentName = complaint.getDepartment() != null ? complaint.getDepartment().getName() : "";

        Map<String, Object> officerMeta = new HashMap<>();
        officerMeta.put("complaintId", complaint.getComplaintId());
        officerMeta.put("title", complaint.getTitle());
        officerMeta.put("department", departmentName);
        officerMeta.put("priority", complaint.getPriority() != null ? complaint.getPriority().name() : "");
        officerMeta.put("assignedBy", currentUser.getId());
        officerMeta.put("assignmentType", "MANUAL");
        officerMeta.put("remarks", request.getRemarks() != null ? request.getRemarks() : "");

        // notify new officer (DB notification)
        notificationService.createAndSendToOfficer(
                officer,
                NotificationType.COMPLAINT_ASSIGNED,
                "New Complaint Assigned",
                "Complaint " + complaint.getComplaintId() + " has been assigned to you.",
                complaint.getComplaintId(),
                officerMeta
        );

        if (complaint.getUser() != null) {
            Map<String, Object> citizenMeta = new HashMap<>();
            citizenMeta.put("complaintId", complaint.getComplaintId());
            citizenMeta.put("status", "IN_PROGRESS");
            citizenMeta.put("department", departmentName);
            citizenMeta.put("officerId", officer.getId());

            // notify citizen (DB notification)
            notificationService.createAndSendToUser(
                    complaint.getUser(),
                    NotificationType.COMPLAINT_STATUS_UPDATED,
                    "Complaint In Progress",
                    "Your complaint " + complaint.getComplaintId() + " is now in progress.",
                    complaint.getComplaintId(),
                    null,
                    citizenMeta
            );
        }

        return toDto(assignment);
    }

    @Override
    public BulkAssignResponseDto bulkAssign(BulkAssignRequest request) {
        if (request == null || request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("Bulk assignment items are required");
        }

        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.DEPARTMENT_ADMIN && currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only department admin or super admin can bulk assign complaints");
        }
        if (currentUser.getRole() == RoleType.DEPARTMENT_ADMIN && currentUser.getDepartment() == null) {
            throw new AccessDeniedException("Current admin is not associated with any department");
        }

        List<BulkAssignResponseDto.BulkAssignItemResultDto> results = new ArrayList<>();
        Set<String> seenComplaintIds = new HashSet<>();
        int succeeded = 0;
        int failed = 0;

        for (BulkAssignRequest.BulkAssignItemRequest item : request.getItems()) {
            String complaintId = item.getComplaintId() != null ? item.getComplaintId().trim() : null;
            Long officerId = item.getOfficerId();

            if (complaintId == null || complaintId.isBlank() || !seenComplaintIds.add(complaintId)) {
                failed++;
                results.add(BulkAssignResponseDto.BulkAssignItemResultDto.builder()
                        .complaintId(complaintId)
                        .officerId(officerId)
                        .success(false)
                        .errorCode("DUPLICATE_OR_INVALID_ITEM")
                        .message("Duplicate or blank complaintId in bulk assignment batch")
                        .build());
                continue;
            }

            AssignComplaintRequest singleRequest = AssignComplaintRequest.builder()
                    .officerId(officerId)
                    .remarks(item.getRemarks())
                    .build();

            try {
                ComplaintAssignmentResponseDto assigned = executeInIsolatedTransaction(complaintId, singleRequest);
                succeeded++;
                results.add(BulkAssignResponseDto.BulkAssignItemResultDto.builder()
                        .complaintId(complaintId)
                        .officerId(officerId)
                        .success(true)
                        .assignment(assigned)
                        .build());
            } catch (AccessDeniedException ex) {
                failed++;
                results.add(buildFailureItem(complaintId, officerId, "ACCESS_DENIED", ex.getMessage()));
            } catch (ResourceNotFoundException ex) {
                failed++;
                results.add(buildFailureItem(complaintId, officerId, "RESOURCE_NOT_FOUND", ex.getMessage()));
            } catch (IllegalStateException ex) {
                failed++;
                results.add(buildFailureItem(complaintId, officerId, "CONFLICT", ex.getMessage()));
            } catch (BadRequestException | IllegalArgumentException ex) {
                failed++;
                results.add(buildFailureItem(complaintId, officerId, "BAD_REQUEST", ex.getMessage()));
            } catch (RuntimeException ex) {
                log.warn("Bulk assignment item failed for complaintId={} errorType={}",
                        complaintId, ex.getClass().getSimpleName());
                failed++;
                results.add(buildFailureItem(complaintId, officerId, "ASSIGNMENT_FAILED",
                        "Failed to assign complaint due to an internal error"));
            }
        }

        return BulkAssignResponseDto.builder()
                .totalRequested(request.getItems().size())
                .succeededCount(succeeded)
                .failedCount(failed)
                .results(results)
                .build();
    }

    private ComplaintAssignmentResponseDto executeInIsolatedTransaction(
            String complaintId,
            AssignComplaintRequest request) {
        if (transactionManager == null) {
            return assignComplaintManually(complaintId, request);
        }
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template.execute(status -> assignComplaintManually(complaintId, request));
    }

    private BulkAssignResponseDto.BulkAssignItemResultDto buildFailureItem(
            String complaintId,
            Long officerId,
            String errorCode,
            String message) {
        return BulkAssignResponseDto.BulkAssignItemResultDto.builder()
                .complaintId(complaintId)
                .officerId(officerId)
                .success(false)
                .errorCode(errorCode)
                .message(message)
                .build();
    }

    private ComplaintAssignmentResponseDto toDto(ComplaintAssignment assignment) {
        return complaintSubResourceMapper.toAssignmentResponseDto(assignment);
    }

}
