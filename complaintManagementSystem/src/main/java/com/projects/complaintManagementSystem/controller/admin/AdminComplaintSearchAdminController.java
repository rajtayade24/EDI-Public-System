package com.projects.complaintManagementSystem.controller.admin;

import com.projects.complaintManagementSystem.service.search.ComplaintSearchSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/search")
@RequiredArgsConstructor
@Tag(name = "Department Admin", description = "Department/Super Admin search index management")
@SecurityRequirement(name = "bearerAuth")
public class AdminComplaintSearchAdminController {

    private final ComplaintSearchSyncService complaintSearchSyncService;

    @Operation(summary = "Rebuild complaint search index", description = "Role: DEPARTMENT_ADMIN or SUPER_ADMIN.")
    @PostMapping("/reindex")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<String> reindex() {
        complaintSearchSyncService.backfillAllComplaints();
        return ResponseEntity.ok("Complaint search index rebuilt successfully");
    }
}