package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.dashboard.CrossDepartmentAnalyticsResponseDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.OfficerComplaintItemListDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.SuperAdminDashboardSummaryResponse;
import com.projects.complaintManagementSystem.service.SuperAdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/super-admin/dashboard")
@RequiredArgsConstructor
@Validated
@Tag(name = "Super Admin", description = "System-wide summary, cross-department analytics, recent complaints, and trends")
@SecurityRequirement(name = "bearerAuth")
public class SuperAdminDashboardController {

    private final SuperAdminDashboardService superAdminDashboardService;

    @Operation(summary = "Get super admin dashboard summary", description = "Role: SUPER_ADMIN.")
    @GetMapping("/summary")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<SuperAdminDashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(superAdminDashboardService.getSummary());
    }

    @GetMapping("/cross-department-analytics")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<CrossDepartmentAnalyticsResponseDto> getCrossDepartmentAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(superAdminDashboardService.getCrossDepartmentAnalytics(from, to));
    }

    @GetMapping("/recent-complaints")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<OfficerComplaintItemListDto>> getRecentComplaints() {
        return ResponseEntity.ok(superAdminDashboardService.getRecentComplaints());
    }

    @GetMapping("/trend")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<List<MonthlyCountDto>> getTrend(
            @RequestParam(defaultValue = "6")
            @Min(value = 1, message = "months must be at least 1")
            @Max(value = 24, message = "months must not exceed 24")
            int months
    ) {
        return ResponseEntity.ok(superAdminDashboardService.getTrend(months));
    }
}