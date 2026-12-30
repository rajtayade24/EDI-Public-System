package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintFile;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Single transactional authority for complaint status transitions,
 * timeline/audit/notification side effects, and orphan-safe cloud file lifecycle.
 */
public interface ComplaintLifecycleService {

    Complaint transitionStatus(
            String complaintId,
            ComplaintStatusUpdateRequest request,
            MultipartFile evidenceFile
    );

    Complaint transitionStatusByComplaintDbId(
            Long complaintDbId,
            ComplaintStatusUpdateRequest request
    );

    void recordManualAssignmentLifecycle(
            Complaint complaint,
            User actor,
            User newOfficer,
            User previousOfficer,
            String remarks
    );

    boolean isTransitionAllowed(
            RoleType actorRole,
            ComplaintStatusType currentStatus,
            ComplaintStatusType targetStatus
    );

    void registerRollbackCleanup(String publicId, String resourceType);

    void safeDeleteCloudFile(String publicId, String resourceType);

    void deleteCloudFilesAfterCommit(List<ComplaintFile> files);
}
