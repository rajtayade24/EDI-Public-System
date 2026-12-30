package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.complaint.SuperAdminComplaintResponse;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/super-admin/complaints")
@Tag(name = "Super Admin", description = "System-wide complaint oversight endpoints")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintAssignmentService complaintAssignmentService;

    /**
     * Super Admin: all complaints with full filtering
     */
    @Operation(summary = "List all complaints across departments", description = "Role: SUPER_ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Page<SuperAdminComplaintResponse>> getAllComplaints(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) ComplaintStatusType status,
            @RequestParam(required = false) AssignmentStatusType assignmentStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "assignedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return ResponseEntity.ok(
                complaintService.getAllComplaints(
                        search, priority, status, assignmentStatus,
                        page, size, sortBy, sortDir));
    }

    @GetMapping("/{complaintId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SuperAdminComplaintResponse> getComplaintByComplaintId(@PathVariable String complaintId) {
        return ResponseEntity.ok(complaintService.getComplaintByComplaintIdForSuperAdmin(complaintId));
    }

    @GetMapping("/assigned-to-me")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Page<SuperAdminComplaintResponse>> getAssignedToSuperAdmin(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) ComplaintStatusType status,
            @RequestParam(required = false) AssignmentStatusType assignmentStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "assignedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        return ResponseEntity.ok(
                complaintService.getComplaintsAssignedToSuperAdmin(
                        search, priority, status, assignmentStatus,
                        page, size, sortBy, sortDir));
    }


}
