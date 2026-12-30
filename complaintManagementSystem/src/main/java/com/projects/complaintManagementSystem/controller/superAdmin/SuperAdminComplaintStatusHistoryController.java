package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.request.ComplaintStatusHistoryRequestDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.service.ComplaintStatusHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/super-admin/status-history")
@Tag(name = "Super Admin", description = "Complaint status history log endpoints")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminComplaintStatusHistoryController {

    private final ComplaintStatusHistoryService complaintStatusHistoryService;

    @Operation(summary = "Append status history entry", description = "Role: SUPER_ADMIN, DEPARTMENT_ADMIN, or OFFICER.")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN','OFFICER')")
    public ResponseEntity<ComplaintStatusHistoryResponse> addStatusHistory(
            @Valid @RequestBody ComplaintStatusHistoryRequestDto request
    ) {
        return ResponseEntity.ok(complaintStatusHistoryService.addStatusHistory(request));
    }

    @GetMapping("/complaint/{complaintId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ComplaintStatusHistoryResponse>> getHistoryByComplaintId(
            @PathVariable String complaintId
    ) {
        return ResponseEntity.ok(complaintStatusHistoryService.getHistoryByComplaintId(complaintId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN')")
    public ResponseEntity<List<ComplaintStatusHistoryResponse>> getAllHistory() {
        return ResponseEntity.ok(complaintStatusHistoryService.getAllHistory());
    }
}