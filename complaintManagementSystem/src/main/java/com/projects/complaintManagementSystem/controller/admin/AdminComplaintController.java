package com.projects.complaintManagementSystem.controller.admin;

import com.projects.complaintManagementSystem.dto.request.AssignComplaintRequest;
import com.projects.complaintManagementSystem.dto.request.BulkAssignRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintEscalationRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintPriorityUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.UpdateComplaintStatusRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.BulkAssignResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.DepartmentAdminComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationResponseDto;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/complaints")
@Validated
@Tag(name = "Department Admin", description = "Department-scoped complaint filtering, assignment, escalation, priority, and status controls")
@SecurityRequirement(name = "bearerAuth")
public class AdminComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintAssignmentService complaintAssignmentService;
    private final Validator validator;

    @Operation(summary = "List complaints assigned to current department admin", description = "Role: DEPARTMENT_ADMIN.")
    @GetMapping("/assigned-to-me")
    @PreAuthorize("hasRole('DEPARTMENT_ADMIN')")
    public ResponseEntity<Page<DepartmentAdminComplaintResponse>> getAssignedToDepartmentAdmin(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) ComplaintStatusType status,
            @RequestParam(required = false) AssignmentStatusType assignmentStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "assignedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return ResponseEntity.ok(
                complaintService.getComplaintsAssignedToDepartmentAdmin(
                        search, priority, status, assignmentStatus,
                        page, size, sortBy, sortDir));
    }

    @GetMapping("/my-department")
    @PreAuthorize("hasRole('DEPARTMENT_ADMIN')")
    public ResponseEntity<Page<DepartmentAdminComplaintResponse>> getMyDepartmentComplaints(
            @RequestParam(required = false) @Size(max = 120, message = "search must not exceed 120 characters") String search,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) ComplaintStatusType status,
            @RequestParam(required = false) ComplaintCategoryType category,
            @RequestParam(required = false) Long officerId,
            @RequestParam(required = false) Boolean assigned,
            @RequestParam(required = false) Boolean overdue,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(
                complaintService.getComplaintsOfCurrentUserDepartment(
                        search, priority, status, category, officerId, assigned, overdue, page, size, sortBy, sortDir));
    }

    @GetMapping("/{complaintId}")
    @PreAuthorize("hasRole('DEPARTMENT_ADMIN')")
    public ResponseEntity<DepartmentAdminComplaintResponse> getComplaintByComplaintId(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getComplaintByComplaintIdForDepartmentAdmin(complaintId));
    }

    @PostMapping(
            value = "/{complaintId}/status",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<DepartmentAdminComplaintResponse> updateStatus(
            @PathVariable String complaintId,
            @RequestPart(value = "metadata", required = false) ComplaintStatusUpdateRequest metadata,
            @RequestPart(value = "image", required = false) MultipartFile imagePart,
            @ModelAttribute UpdateComplaintStatusRequest request) {

        ComplaintStatusUpdateRequest effectiveRequest = metadata != null
                ? metadata
                : ComplaintStatusUpdateRequest.fromLegacy(request);

        Set<ConstraintViolation<ComplaintStatusUpdateRequest>> violations = validator.validate(effectiveRequest);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        MultipartFile effectiveImage = (imagePart != null && !imagePart.isEmpty())
                ? imagePart
                : (request != null ? request.getImage() : null);

        return ResponseEntity.ok(
                complaintService.updateComplaintStatusForAdmin(complaintId, effectiveRequest, effectiveImage));
    }

    @PostMapping("/{complaintId}/reassign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN')")
    public ResponseEntity<ComplaintAssignmentResponseDto> reassignComplaint(
            @PathVariable String complaintId,
            @Valid @RequestBody AssignComplaintRequest request) {

        return ResponseEntity.ok(
                complaintAssignmentService.assignComplaintManually(complaintId, request));
    }

    @PostMapping("/bulk-assign")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<BulkAssignResponseDto> bulkAssign(
            @Valid @RequestBody BulkAssignRequest request) {

        return ResponseEntity.ok(complaintAssignmentService.bulkAssign(request));
    }

    @PatchMapping("/{complaintId}/priority")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<DepartmentAdminComplaintResponse> updatePriority(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintPriorityUpdateRequest request) {

        return ResponseEntity.ok(complaintService.updateComplaintPriority(complaintId, request));
    }

    @PostMapping("/{complaintId}/escalate")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<EscalationResponseDto> escalateComplaint(
            @PathVariable String complaintId,
            @Valid @RequestBody ComplaintEscalationRequest request) {

        return ResponseEntity.ok(complaintService.escalateComplaint(complaintId, request));
    }
}
