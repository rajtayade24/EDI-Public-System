package com.projects.complaintManagementSystem.controller.officer;

import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.UpdateComplaintStatusRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.OfficerComplaintResponse;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/officer/complaints")
@Tag(name = "Officer", description = "Field officer assigned complaint queue, work-notes, and resolution endpoints")
@SecurityRequirement(name = "bearerAuth")
public class OfficerComplaintController {

    private final ComplaintService complaintService;
    private final Validator validator;

    @Operation(summary = "List complaints assigned to authenticated officer", description = "Role: OFFICER.")
    @GetMapping("/assigned-to-me")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<Page<OfficerComplaintResponse>> getAssignedToOfficer(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) ComplaintStatusType status,
            @RequestParam(required = false) AssignmentStatusType assignmentStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "assignedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return ResponseEntity.ok(
                complaintService.getComplaintsAssignedToOfficer(
                        search, priority, status, assignmentStatus,
                        page, size, sortBy, sortDir));
    }

    @GetMapping("/{complaintId}")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<OfficerComplaintResponse> getAssignedToOfficerById(
            @PathVariable String complaintId) {

        return ResponseEntity.ok(complaintService.getComplaintsAssignedToOfficerById(complaintId));
    }

    @PostMapping(
            value = "/{complaintId}/status",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAnyRole('OFFICER')")
    public ResponseEntity<OfficerComplaintResponse> updateStatus(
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
                complaintService.updateComplaintStatusForOfficer(
                        complaintId,
                        effectiveRequest,
                        effectiveImage
                )
        );
    }

    @GetMapping("/{complaintId}/comments")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<List<ComplaintCommentResponseDto>> getComments(
            @PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getOfficerComments(complaintId));
    }

    @PostMapping("/{complaintId}/comments")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<ComplaintCommentResponseDto> addComment(
            @PathVariable String complaintId,
            @Valid @RequestBody OfficerCommentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.addOfficerComment(complaintId, request));
    }
}
