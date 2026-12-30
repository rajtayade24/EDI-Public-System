package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.request.AccountStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerDepartmentTransferRequest;
import com.projects.complaintManagementSystem.dto.response.user.OfficerResponseDto;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.DepartmentService;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/super-admin/officers")
@Tag(name = "Super Admin", description = "Global officer directory, status changes, and department transfers")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminOfficerController {

    private final DepartmentService departmentService;
    private final UserService userService;
    private final ComplaintAssignmentService complaintAssignmentService;

    @Operation(summary = "List all officers across departments", description = "Role: SUPER_ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Page<OfficerResponseDto>> getAllOfficers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) AccountStatusType accountStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(
                userService.getAllOfficers(search, departmentId, accountStatus, page, size, sortBy, sortDir)
        );
    }

    @GetMapping("/my-department")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Page<OfficerResponseDto>> getOfficersOfMyDepartment(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) AccountStatusType accountStatus,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(
                userService.getOfficersOfCurrentAdminDepartment(search, accountStatus, page, size, sortBy, sortDir)
        );
    }

    @PatchMapping("/{officerId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<OfficerResponseDto> updateOfficerStatus(
            @PathVariable Long officerId,
            @Valid @RequestBody AccountStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateOfficerAccountStatus(officerId, request));
    }

    @PatchMapping("/{officerId}/department")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<OfficerResponseDto> transferOfficerDepartment(
            @PathVariable Long officerId,
            @Valid @RequestBody OfficerDepartmentTransferRequest request
    ) {
        return ResponseEntity.ok(userService.transferOfficerDepartment(officerId, request));
    }
}