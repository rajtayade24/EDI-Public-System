package com.projects.complaintManagementSystem.controller.citizen;

import com.projects.complaintManagementSystem.dto.request.CitizenCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.CitizenFeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.response.ComplaintTrackingResponse;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenTimelineEventDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.service.ComplaintService;
import com.projects.complaintManagementSystem.service.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Citizen complaint endpoints scoped strictly to complaints owned by the authenticated citizen.
 */
@RestController
@RequestMapping("/api/citizen/complaints")
@RequiredArgsConstructor
@Validated
@Tag(name = "Citizen", description = "Citizen-owned complaint tracking, timeline, comments, attachments, and feedback")
@SecurityRequirement(name = "bearerAuth")
public class CitizenComplaintController {

    private final ComplaintService complaintService;
    private final FeedbackService feedbackService;

    @Operation(summary = "List own complaints (paginated)", description = "Role: CITIZEN. Filters own complaints by search, status, priority, category, sortBy, and sortDir.")
    @GetMapping
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<PagedResponse<CitizenComplaintResponse>> getMyComplaintsPaged(
            @RequestParam(required = false) @Size(max = 120, message = "search must not exceed 120 characters") String search,
            @RequestParam(required = false) ComplaintStatusType status,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) ComplaintCategoryType category,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "10") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(
                complaintService.getMyComplaintsPaged(search, status, priority, category, page, size, sortBy, sortDir)
        );
    }

    @GetMapping("/{complaintId}")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<CitizenComplaintResponse> getComplaintByComplaintId(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getComplaintByComplaintIdForCitizen(complaintId));
    }

    @GetMapping("/{complaintId}/track")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<ComplaintTrackingResponse> getTrackingDetails(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getComplaintTrackingDetailsForCitizen(complaintId));
    }

    @GetMapping("/{complaintId}/timeline")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<CitizenTimelineEventDto>> getTimeline(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getCitizenTimeline(complaintId));
    }

    @GetMapping("/{complaintId}/comments")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<ComplaintCommentResponseDto>> getComments(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getCitizenComments(complaintId));
    }

    @PostMapping("/{complaintId}/comments")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<ComplaintCommentResponseDto> addComment(
            @PathVariable String complaintId,
            @Valid @RequestBody CitizenCommentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.addCitizenComment(complaintId, request));
    }

    @GetMapping("/{complaintId}/attachments")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<ComplaintFileResponseDto>> getAttachments(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getCitizenAttachments(complaintId));
    }

    @PostMapping(value = "/{complaintId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<ComplaintFileResponseDto> uploadAttachment(
            @PathVariable String complaintId,
            @RequestPart("file") MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(complaintService.addCitizenAttachment(complaintId, file));
    }

    @GetMapping("/{complaintId}/feedback")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<FeedbackResponseDto> getFeedback(@PathVariable String complaintId) {
        return ResponseEntity.ok(feedbackService.getCitizenFeedback(complaintId));
    }

    @PostMapping("/{complaintId}/feedback")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<FeedbackResponseDto> submitFeedback(
            @PathVariable String complaintId,
            @Valid @RequestBody CitizenFeedbackRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.submitCitizenFeedback(complaintId, request));
    }
}

