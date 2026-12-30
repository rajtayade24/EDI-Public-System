package com.projects.complaintManagementSystem.controller.admin;

import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentAdminDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.DepartmentComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentPerformanceReportDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.service.DepartmentAdminDashboardService;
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
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@Validated
@Tag(name = "Department Admin", description = "Department performance report, summary, and monthly trends")
@SecurityRequirement(name = "bearerAuth")
public class AdminDashboardController {

    private final DepartmentAdminDashboardService departmentAdminDashboardService;

    @Operation(summary = "Get department dashboard summary", description = "Role: DEPARTMENT_ADMIN.")
    @GetMapping("/summary")
    @PreAuthorize("hasRole('DEPARTMENT_ADMIN')")
    public ResponseEntity<DepartmentAdminDashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(departmentAdminDashboardService.getSummary());
    }

    @GetMapping("/performance")
    @PreAuthorize("hasAnyRole('DEPARTMENT_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<DepartmentPerformanceReportDto> getPerformanceReport(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return ResponseEntity.ok(departmentAdminDashboardService.getPerformanceReport(departmentId, from, to));
    }


    @GetMapping("/recent-complaints")
    @PreAuthorize("hasRole('DEPARTMENT_ADMIN')")
    public ResponseEntity<List<DepartmentComplaintListItemDto>> getRecentComplaints() {
        return ResponseEntity.ok(departmentAdminDashboardService.getRecentComplaints());
    }

    @GetMapping("/trend")
    @PreAuthorize("hasRole('DEPARTMENT_ADMIN')")
    public ResponseEntity<List<MonthlyCountDto>> getTrend(
            @RequestParam(defaultValue = "6")
            @Min(value = 1, message = "months must be at least 1")
            @Max(value = 24, message = "months must not exceed 24")
            int months) {
        return ResponseEntity.ok(departmentAdminDashboardService.getTrend(months));
    }
}