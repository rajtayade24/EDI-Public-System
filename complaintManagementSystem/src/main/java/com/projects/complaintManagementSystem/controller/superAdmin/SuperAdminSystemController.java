package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.system.SystemHealthResponseDto;
import com.projects.complaintManagementSystem.service.SystemHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/super-admin/system")
@RequiredArgsConstructor
@Tag(name = "Super Admin", description = "Aggregated dependency health monitoring without exposing secrets")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminSystemController {

    private final SystemHealthService systemHealthService;

    @Operation(summary = "Get aggregated system health", description = "Role: SUPER_ADMIN.")
    @GetMapping("/health")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SystemHealthResponseDto> getSystemHealth() {
        return ResponseEntity.ok(systemHealthService.getSystemHealth());
    }
}
