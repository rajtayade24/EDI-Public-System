package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/super-admin/assignments")
@Tag(name = "Super Admin", description = "Complaint assignment records inspection and deletion")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminComplaintAssignmentController {

    private final ComplaintAssignmentService complaintAssignmentService;

    @Operation(summary = "Get assignment by numeric complaint ID", description = "Role: SUPER_ADMIN, DEPARTMENT_ADMIN, or OFFICER.")
    @GetMapping("/complaint/{complaintId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN','OFFICER')")
    public ResponseEntity<ComplaintAssignmentResponseDto> getByComplaintId(@PathVariable Long complaintId) {
        return ResponseEntity.ok(complaintAssignmentService.getAssignmentByComplaintId(complaintId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN','OFFICER')")
    public ResponseEntity<List<ComplaintAssignmentResponseDto>> getAll() {
        return ResponseEntity.ok(complaintAssignmentService.getAllAssignments());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','DEPARTMENT_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        complaintAssignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
}