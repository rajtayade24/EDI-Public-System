package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.ComplaintFile;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.messaging.ComplaintEventType;
import com.projects.complaintManagementSystem.messaging.RabbitEventPublisher;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.messaging.dto.ComplaintEvent;
import com.projects.complaintManagementSystem.messaging.dto.PushNotificationEvent;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.service.CloudService;
import com.projects.complaintManagementSystem.service.ComplaintLifecycleService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintLifecycleServiceImpl implements ComplaintLifecycleService {

    private static final Set<ComplaintStatusType> OFFICER_ALLOWED_TARGETS = EnumSet.of(
            ComplaintStatusType.IN_PROGRESS,
            ComplaintStatusType.RESOLVED,
            ComplaintStatusType.REJECTED
    );

    private static final Map<ComplaintStatusType, Set<ComplaintStatusType>> ADMIN_TRANSITIONS = Map.of(
            ComplaintStatusType.PENDING, EnumSet.of(
                    ComplaintStatusType.UNDER_REVIEW,
                    ComplaintStatusType.IN_PROGRESS,
                    ComplaintStatusType.RESOLVED,
                    ComplaintStatusType.REJECTED
            ),
            ComplaintStatusType.UNDER_REVIEW, EnumSet.of(
                    ComplaintStatusType.PENDING,
                    ComplaintStatusType.IN_PROGRESS,
                    ComplaintStatusType.RESOLVED,
                    ComplaintStatusType.REJECTED
            ),
            ComplaintStatusType.IN_PROGRESS, EnumSet.of(
                    ComplaintStatusType.UNDER_REVIEW,
                    ComplaintStatusType.RESOLVED,
                    ComplaintStatusType.REJECTED
            ),
            ComplaintStatusType.RESOLVED, EnumSet.noneOf(ComplaintStatusType.class),
            ComplaintStatusType.REJECTED, EnumSet.noneOf(ComplaintStatusType.class)
    );

    private final ComplaintRepository complaintRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final UserService userService;
    private final CloudService cloudService;
    private final RabbitEventPublisher rabbitEventPublisher;
    private final ComplaintSearchSyncService complaintSearchSyncService;

    @Override
    @Transactional
    public Complaint transitionStatus(
            String complaintId,
            ComplaintStatusUpdateRequest request,
            MultipartFile evidenceFile
    ) {
        Complaint complaint = complaintRepository.findByComplaintId(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        return applyStatusTransition(complaint, request, evidenceFile);
    }

    @Override
    @Transactional
    public Complaint transitionStatusByComplaintDbId(
            Long complaintDbId,
            ComplaintStatusUpdateRequest request
    ) {
        Complaint complaint = complaintRepository.findById(complaintDbId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        return applyStatusTransition(complaint, request, null);
    }

    @Override
    @Transactional
    public void recordManualAssignmentLifecycle(
            Complaint complaint,
            User actor,
            User newOfficer,
            User previousOfficer,
            String remarks
    ) {
        if (complaint == null || actor == null || newOfficer == null) {
            throw new IllegalArgumentException("Complaint, actor, and target officer are required");
        }
        if (complaint.getStatus() == ComplaintStatusType.RESOLVED
                || complaint.getStatus() == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Closed complaints cannot be assigned");
        }

        ComplaintStatusType oldStatus = complaint.getStatus();
        boolean statusChanged = oldStatus != ComplaintStatusType.IN_PROGRESS;
        if (statusChanged) {
            validateTransition(actor.getRole(), oldStatus, ComplaintStatusType.IN_PROGRESS);
            complaint.setStatus(ComplaintStatusType.IN_PROGRESS);
            complaint.setUpdatedAt(LocalDateTime.now());
            complaintRepository.save(complaint);
        }

        String historyRemarks = (remarks != null && !remarks.isBlank())
                ? remarks
                : (previousOfficer != null
                ? "Complaint manually reassigned to officer"
                : "Complaint manually assigned to officer");

        ComplaintStatusHistory savedHistory = complaintStatusHistoryRepository.save(
                ComplaintStatusHistory.builder()
                        .complaint(complaint)
                        .status(ComplaintStatusType.IN_PROGRESS)
                        .remarks(historyRemarks)
                        .updatedBy(actor)
                        .build()
        );
        if (complaint.getStatusHistory() != null) {
            complaint.getStatusHistory().add(savedHistory);
        }

        runAfterCommit(() -> {
            if (statusChanged) {
                rabbitEventPublisher.publishAuditEvent(
                        AuditEvent.builder()
                                .actorId(actor.getId())
                                .actionType(ActionType.UPDATE)
                                .entityName(EntityNameType.COMPLAINT)
                                .entityId(complaint.getId())
                                .oldValue(oldStatus)
                                .newValue(ComplaintStatusType.IN_PROGRESS)
                                .remarks("Complaint status updated on manual assignment")
                                .build()
                );
            }

            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(actor.getId())
                            .actionType(ActionType.ASSIGN)
                            .entityName(EntityNameType.COMPLAINT_ASSIGNMENT)
                            .entityId(complaint.getId())
                            .oldValue(previousOfficer != null ? previousOfficer.getId() : null)
                            .newValue(newOfficer.getId())
                            .remarks("Complaint manually assigned")
                            .build()
            );

            if (complaintSearchSyncService != null) {
                complaintSearchSyncService.indexComplaint(complaint);
            }

            rabbitEventPublisher.publishComplaintEvent(
                    ComplaintEvent.builder()
                            .eventType(ComplaintEventType.COMPLAINT_ASSIGNED)
                            .complaintDbId(complaint.getId())
                            .complaintId(complaint.getComplaintId())
                            .userId(complaint.getUser() != null ? complaint.getUser().getId() : null)
                            .officerId(newOfficer.getId())
                            .title(complaint.getTitle())
                            .description(complaint.getDescription())
                            .department(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                            .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                            .priority(complaint.getPriority())
                            .status(complaint.getStatus())
                            .createdAt(complaint.getCreatedAt())
                            .metadata(Map.of(
                                    "complaintId", complaint.getComplaintId(),
                                    "status", complaint.getStatus().name(),
                                    "officerId", newOfficer.getId()
                            ))
                            .build()
            );

            rabbitEventPublisher.publishNotificationJob(
                    PushNotificationEvent.builder()
                            .eventType("COMPLAINT_ASSIGNED")
                            .userId(complaint.getUser() != null ? complaint.getUser().getId() : null)
                            .officerId(newOfficer.getId())
                            .title("Complaint Assigned")
                            .body("Complaint " + complaint.getComplaintId() + " has been assigned for handling.")
                            .complaintId(complaint.getComplaintId())
                            .data(Map.of(
                                    "complaintId", complaint.getComplaintId(),
                                    "type", "COMPLAINT_ASSIGNED",
                                    "status", complaint.getStatus().name()
                            ))
                            .build()
            );
        });
    }

    @Override
    public boolean isTransitionAllowed(
            RoleType actorRole,
            ComplaintStatusType currentStatus,
            ComplaintStatusType targetStatus
    ) {
        if (actorRole == null || currentStatus == null || targetStatus == null) {
            return false;
        }
        if (currentStatus == targetStatus) {
            return false;
        }
        if (currentStatus == ComplaintStatusType.RESOLVED || currentStatus == ComplaintStatusType.REJECTED) {
            return false;
        }

        return switch (actorRole) {
            case CITIZEN -> false;
            case OFFICER -> OFFICER_ALLOWED_TARGETS.contains(targetStatus);
            case DEPARTMENT_ADMIN, SUPER_ADMIN ->
                    ADMIN_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(targetStatus);
        };
    }

    @Override
    public void registerRollbackCleanup(String publicId, String resourceType) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    if (status != TransactionSynchronization.STATUS_COMMITTED) {
                        safeDeleteCloudFile(publicId, resourceType);
                    }
                }
            });
        }
    }

    @Override
    public void safeDeleteCloudFile(String publicId, String resourceType) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        try {
            if (resourceType != null && !resourceType.isBlank()) {
                cloudService.deleteFile(publicId, resourceType);
            } else {
                cloudService.deleteFile(publicId);
            }
        } catch (Exception ex) {
            log.warn("Failed to cleanup cloud file: {}", ex.getClass().getSimpleName());
        }
    }

    @Override
    public void deleteCloudFilesAfterCommit(List<ComplaintFile> files) {
        if (files == null || files.isEmpty()) {
            return;
        }
        List<ComplaintFile> snapshot = files.stream()
                .filter(f -> f != null && f.getPublicId() != null && !f.getPublicId().isBlank())
                .map(f -> ComplaintFile.builder()
                        .publicId(f.getPublicId())
                        .resourceType(f.getResourceType())
                        .url(f.getUrl())
                        .build())
                .toList();
        if (snapshot.isEmpty()) {
            return;
        }
        runAfterCommit(() -> {
            for (ComplaintFile file : snapshot) {
                safeDeleteCloudFile(file.getPublicId(), file.getResourceType());
            }
        });
    }

    private Complaint applyStatusTransition(
            Complaint complaint,
            ComplaintStatusUpdateRequest request,
            MultipartFile evidenceFile
    ) {
        if (request == null || request.getStatus() == null) {
            throw new IllegalArgumentException("Target status is required");
        }

        User currentUser = userService.getCurrentUser();
        ComplaintAssignment activeAssignment = authorizeAndResolveAssignment(complaint, currentUser);

        ComplaintStatusType oldStatus = complaint.getStatus();
        ComplaintStatusType newStatus = request.getStatus();
        validateTransition(currentUser.getRole(), oldStatus, newStatus);

        if ((newStatus == ComplaintStatusType.RESOLVED || newStatus == ComplaintStatusType.REJECTED)
                && (request.getRemarks() == null || request.getRemarks().isBlank())) {
            throw new BadRequestException("Remarks are required when resolving or rejecting a complaint");
        }

        if (evidenceFile != null && !evidenceFile.isEmpty()) {
            if (evidenceFile.getSize() > 5L * 1024L * 1024L) {
                throw new BadRequestException("Evidence file exceeds maximum allowed size of 5 MB");
            }
            String contentType = evidenceFile.getContentType() != null
                    ? evidenceFile.getContentType().trim().toLowerCase(java.util.Locale.ROOT)
                    : "";
            if (!Set.of("image/png", "image/jpeg", "image/jpg", "image/webp", "application/pdf").contains(contentType)) {
                throw new BadRequestException("Unsupported evidence file type; allowed types are PNG, JPEG, WEBP, or PDF");
            }
        }

        AssignmentStatusType oldAssignmentStatus = activeAssignment != null
                ? activeAssignment.getAssignmentStatus()
                : null;

        String imageUrl = null;
        String publicId = null;
        String resourceType = null;

        try {
            if (evidenceFile != null && !evidenceFile.isEmpty()) {
                var uploadedFile = cloudService.uploadFile(evidenceFile);
                imageUrl = uploadedFile.getUrl();
                publicId = uploadedFile.getPublicId();
                resourceType = uploadedFile.getResourceType();
                registerRollbackCleanup(publicId, resourceType);

                complaint.getComplaintFiles().add(
                        ComplaintFile.builder()
                                .url(imageUrl)
                                .publicId(publicId)
                                .resourceType(resourceType)
                                .build()
                );
            }

            complaint.setStatus(newStatus);
            complaint.setUpdatedAt(LocalDateTime.now());
            complaintRepository.save(complaint);

            String effectiveRemarks = (request.getRemarks() != null && !request.getRemarks().isBlank())
                    ? request.getRemarks()
                    : "Complaint status updated to " + newStatus.name();

            ComplaintStatusHistory savedHistory = complaintStatusHistoryRepository.save(
                    ComplaintStatusHistory.builder()
                            .complaint(complaint)
                            .status(newStatus)
                            .remarks(effectiveRemarks)
                            .imageUrl(imageUrl)
                            .imagePublicId(publicId)
                            .resourceType(resourceType)
                            .updatedBy(currentUser)
                            .build()
            );
            if (complaint.getStatusHistory() != null) {
                complaint.getStatusHistory().add(savedHistory);
            }

            boolean closedAssignment = false;
            AssignmentStatusType closedAssignmentStatus = null;
            if (activeAssignment != null
                    && (newStatus == ComplaintStatusType.RESOLVED || newStatus == ComplaintStatusType.REJECTED)) {
                closedAssignmentStatus = (newStatus == ComplaintStatusType.RESOLVED)
                        ? AssignmentStatusType.COMPLETED
                        : AssignmentStatusType.REJECTED;
                activeAssignment.setActive(false);
                activeAssignment.setClosedAt(LocalDateTime.now());
                activeAssignment.setAssignmentStatus(closedAssignmentStatus);
                complaintAssignmentRepository.save(activeAssignment);
                closedAssignment = true;
            }

            Long officerId = (activeAssignment != null && activeAssignment.getOfficer() != null)
                    ? activeAssignment.getOfficer().getId()
                    : null;

            publishTransitionEvents(
                    complaint,
                    currentUser,
                    oldStatus,
                    newStatus,
                    effectiveRemarks,
                    imageUrl,
                    publicId,
                    resourceType,
                    officerId,
                    closedAssignment,
                    oldAssignmentStatus,
                    closedAssignmentStatus
            );

            return complaint;
        } catch (Exception ex) {
            if (!TransactionSynchronizationManager.isSynchronizationActive() && publicId != null) {
                safeDeleteCloudFile(publicId, resourceType);
            }
            throw ex;
        }
    }

    private ComplaintAssignment authorizeAndResolveAssignment(Complaint complaint, User currentUser) {
        RoleType role = currentUser.getRole();
        if (role == RoleType.CITIZEN) {
            throw new AccessDeniedException("Citizens are not permitted to update complaint status");
        }

        ComplaintAssignment activeAssignment = complaintAssignmentRepository
                .findByComplaint_IdAndActiveTrue(complaint.getId())
                .orElse(null);

        if (role == RoleType.OFFICER) {
            boolean isAssignedActive = activeAssignment != null
                    && activeAssignment.getOfficer() != null
                    && activeAssignment.getOfficer().getId().equals(currentUser.getId());
            if (!isAssignedActive) {
                throw new AccessDeniedException("You are not actively assigned to this complaint");
            }
            return activeAssignment;
        }

        if (role == RoleType.DEPARTMENT_ADMIN) {
            if (currentUser.getDepartment() == null
                    || complaint.getDepartment() == null
                    || !currentUser.getDepartment().getId().equals(complaint.getDepartment().getId())) {
                throw new AccessDeniedException("You can only manage complaints belonging to your department");
            }
        }

        return activeAssignment;
    }

    private void validateTransition(
            RoleType actorRole,
            ComplaintStatusType currentStatus,
            ComplaintStatusType targetStatus
    ) {
        if (currentStatus == targetStatus) {
            throw new IllegalStateException("Complaint already has this status");
        }
        if (currentStatus == ComplaintStatusType.RESOLVED || currentStatus == ComplaintStatusType.REJECTED) {
            throw new IllegalStateException("Closed complaint cannot be modified");
        }
        if (!isTransitionAllowed(actorRole, currentStatus, targetStatus)) {
            throw new IllegalStateException(
                    "Transition from " + currentStatus + " to " + targetStatus
                            + " is not allowed for role " + actorRole
            );
        }
    }

    private void publishTransitionEvents(
            Complaint complaint,
            User actor,
            ComplaintStatusType oldStatus,
            ComplaintStatusType newStatus,
            String remarks,
            String imageUrl,
            String publicId,
            String resourceType,
            Long officerId,
            boolean closedAssignment,
            AssignmentStatusType oldAssignmentStatus,
            AssignmentStatusType newAssignmentStatus
    ) {
        Map<String, Object> metadata = Map.of(
                "complaintId", complaint.getComplaintId(),
                "status", newStatus.name(),
                "remarks", remarks,
                "updatedAt", LocalDateTime.now().toString()
        );

        runAfterCommit(() -> {
            if (complaintSearchSyncService != null) {
                complaintSearchSyncService.indexComplaint(complaint);
            }

            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(actor.getId())
                            .actionType(ActionType.UPDATE)
                            .entityName(EntityNameType.COMPLAINT)
                            .entityId(complaint.getId())
                            .oldValue(oldStatus)
                            .newValue(newStatus)
                            .remarks("Complaint status updated")
                            .build()
            );

            rabbitEventPublisher.publishAuditEvent(
                    AuditEvent.builder()
                            .actorId(actor.getId())
                            .actionType(ActionType.CREATE)
                            .entityName(EntityNameType.COMPLAINT_STATUS_HISTORY)
                            .entityId(complaint.getId())
                            .newValue(newStatus)
                            .remarks("Status history saved for complaint")
                            .build()
            );

            rabbitEventPublisher.publishComplaintEvent(
                    ComplaintEvent.builder()
                            .eventType(ComplaintEventType.COMPLAINT_STATUS_UPDATED)
                            .complaintDbId(complaint.getId())
                            .complaintId(complaint.getComplaintId())
                            .userId(complaint.getUser() != null ? complaint.getUser().getId() : null)
                            .officerId(officerId)
                            .title(complaint.getTitle())
                            .description(complaint.getDescription())
                            .department(complaint.getDepartment() != null ? complaint.getDepartment().getName() : null)
                            .category(complaint.getCategory() != null ? complaint.getCategory().name() : null)
                            .priority(complaint.getPriority())
                            .status(newStatus)
                            .latitude(complaint.getLatitude())
                            .longitude(complaint.getLongitude())
                            .locationHint(complaint.getLocationHint())
                            .primaryImageUrl(imageUrl)
                            .imagePublicId(publicId)
                            .resourceType(resourceType)
                            .createdAt(complaint.getCreatedAt())
                            .metadata(metadata)
                            .build()
            );

            rabbitEventPublisher.publishNotificationJob(
                    PushNotificationEvent.builder()
                            .eventType("COMPLAINT_STATUS_UPDATED")
                            .userId(complaint.getUser() != null ? complaint.getUser().getId() : null)
                            .officerId(officerId)
                            .title("Complaint Status Updated")
                            .body("Your complaint " + complaint.getComplaintId() + " status has been updated to " + newStatus.name() + ".")
                            .complaintId(complaint.getComplaintId())
                            .data(Map.of(
                                    "complaintId", complaint.getComplaintId(),
                                    "type", "COMPLAINT_STATUS_UPDATED",
                                    "status", newStatus.name()
                            ))
                            .build()
            );

            if (closedAssignment) {
                rabbitEventPublisher.publishAuditEvent(
                        AuditEvent.builder()
                                .actorId(actor.getId())
                                .actionType(ActionType.UPDATE)
                                .entityName(EntityNameType.COMPLAINT_ASSIGNMENT)
                                .entityId(complaint.getId())
                                .oldValue(oldAssignmentStatus)
                                .newValue(newAssignmentStatus)
                                .remarks("Active assignment closed after complaint status change to " + newStatus.name())
                                .build()
                );

                if (newStatus == ComplaintStatusType.RESOLVED) {
                    rabbitEventPublisher.publishNotificationJob(
                            PushNotificationEvent.builder()
                                    .eventType("COMPLAINT_RESOLVED")
                                    .userId(complaint.getUser() != null ? complaint.getUser().getId() : null)
                                    .officerId(officerId)
                                    .title("Complaint Resolved")
                                    .body("Your complaint " + complaint.getComplaintId() + " has been resolved successfully.")
                                    .complaintId(complaint.getComplaintId())
                                    .data(Map.of(
                                            "complaintId", complaint.getComplaintId(),
                                            "type", "COMPLAINT_RESOLVED",
                                            "status", "RESOLVED"
                                    ))
                                    .build()
                    );
                }
            }
        });
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }
}
