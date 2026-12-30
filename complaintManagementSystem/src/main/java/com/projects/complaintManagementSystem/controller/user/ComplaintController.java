package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.request.ComplaintCreateRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/complaints")
@Validated
@Tag(name = "Citizen", description = "Complaint submission, legacy citizen listing, and history endpoints")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final Validator validator;

    @Operation(
            summary = "Submit and analyze citizen complaint",
            description = "Role: CITIZEN. Accepts multipart/form-data (`metadata` JSON part or flat form fields `complaint_text`, `category`, `latitude`, `longitude`, `location_hint`) plus optional `image` file."
    )
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<CitizenComplaintResponse> analyzeComplaint(
            @Parameter(description = "Optional JSON ComplaintCreateRequest part") @RequestPart(value = "metadata", required = false) ComplaintCreateRequest metadata,
            @Parameter(description = "Complaint text (required when metadata part is omitted)", example = "Blocked drainage line near Sector 4 clinic") @RequestParam(value = "complaint_text", required = false) String complaintText,
            @Parameter(description = "Optional civic category hint", example = "SANITATION") @RequestParam(value = "category", required = false) String category,
            @Parameter(description = "Optional evidence image (JPEG/PNG/WEBP, max 10MB)") @RequestPart(value = "image", required = false) MultipartFile image,
            @Parameter(description = "Optional latitude (-90 to 90)", example = "18.5204") @RequestParam(value = "latitude", required = false) Double latitude,
            @Parameter(description = "Optional longitude (-180 to 180)", example = "73.8567") @RequestParam(value = "longitude", required = false) Double longitude,
            @Parameter(description = "Optional landmark hint", example = "Opposite Civic Clinic Gate") @RequestParam(value = "location_hint", required = false) String locationHint) throws IOException {
        ComplaintCreateRequest effectiveRequest = metadata != null
                ? metadata
                : ComplaintCreateRequest.builder()
                .complaintText(complaintText)
                .category(category)
                .latitude(latitude)
                .longitude(longitude)
                .locationHint(locationHint)
                .build();

        Set<ConstraintViolation<ComplaintCreateRequest>> violations = validator.validate(effectiveRequest);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        return ResponseEntity.ok(complaintService.analyzeComplaint(effectiveRequest, image));
    }

    @DeleteMapping("/{complaintId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteComplaint(@PathVariable String complaintId) {
        complaintService.deleteComplaintByComplaintId(complaintId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<CitizenComplaintResponse>> getMyComplaints() {
        return ResponseEntity.ok(complaintService.getMyComplaints());
    }

    @GetMapping("/{complaintId}/history")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ComplaintStatusHistoryResponse>> getComplaintHistory(
            @PathVariable String complaintId
    ) {
        return ResponseEntity.ok(complaintService.getComplaintHistory(complaintId));
    }
}
