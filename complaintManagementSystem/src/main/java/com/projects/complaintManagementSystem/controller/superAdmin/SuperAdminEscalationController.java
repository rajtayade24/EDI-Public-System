package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationMonitorItemDto;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EscalationLevel;
import com.projects.complaintManagementSystem.service.EscalationMonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/super-admin/escalations")
@RequiredArgsConstructor
@Validated
@Tag(name = "Super Admin", description = "System-wide escalation monitoring")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminEscalationController {

    private final EscalationMonitorService escalationMonitorService;

    @Operation(summary = "List escalations with filters", description = "Role: SUPER_ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<PagedResponse<EscalationMonitorItemDto>> getEscalations(
            @RequestParam(required = false) EscalationLevel level,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) ComplaintStatusType complaintStatus,
            @RequestParam(required = false) Long escalatedToUserId,
            @RequestParam(required = false) @Size(max = 120) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        return ResponseEntity.ok(
                escalationMonitorService.getEscalations(
                        level, departmentId, complaintStatus, escalatedToUserId,
                        search, from, to, page, size, sortBy, sortDir
                )
        );
    }
}
