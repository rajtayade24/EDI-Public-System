package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.request.SlaPolicyCreateRequest;
import com.projects.complaintManagementSystem.dto.request.SlaPolicyUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.department.SlaPolicyResponseDto;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.service.SlaPolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/super-admin/sla-policies")
@RequiredArgsConstructor
@Validated
@Tag(name = "Super Admin", description = "Department & priority SLA policy configuration")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminSlaPolicyController {

    private final SlaPolicyService slaPolicyService;

    @Operation(summary = "List SLA policies (paginated)", description = "Role: SUPER_ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<PagedResponse<SlaPolicyResponseDto>> getSlaPolicies(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) PriorityType priority,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        return ResponseEntity.ok(
                slaPolicyService.getSlaPolicies(departmentId, priority, active, page, size, sortBy, sortDir)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SlaPolicyResponseDto> createSlaPolicy(
            @Valid @RequestBody SlaPolicyCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(slaPolicyService.createSlaPolicy(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SlaPolicyResponseDto> updateSlaPolicy(
            @PathVariable Long id,
            @Valid @RequestBody SlaPolicyUpdateRequest request
    ) {
        return ResponseEntity.ok(slaPolicyService.updateSlaPolicy(id, request));
    }
}
