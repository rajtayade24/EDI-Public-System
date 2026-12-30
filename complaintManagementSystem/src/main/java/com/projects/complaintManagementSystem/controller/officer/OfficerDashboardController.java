package com.projects.complaintManagementSystem.controller.officer;

import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerAssignedComplaintDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerWorkloadSummaryDto;
import com.projects.complaintManagementSystem.service.OfficerDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/officer/dashboard")
@RequiredArgsConstructor
@Validated
@Tag(name = "Officer", description = "Officer dashboard workload, summary, recent assignments, and trends")
@SecurityRequirement(name = "bearerAuth")
public class OfficerDashboardController {

    private final OfficerDashboardService officerDashboardService;

    @Operation(summary = "Get officer dashboard summary", description = "Role: OFFICER.")
    @GetMapping("/summary")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<OfficerDashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(officerDashboardService.getSummary());
    }

    @GetMapping("/workload")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<OfficerWorkloadSummaryDto> getWorkloadSummary() {
        return ResponseEntity.ok(officerDashboardService.getWorkloadSummary());
    }

    @GetMapping("/recent-assignments")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<List<OfficerAssignedComplaintDto>> getRecentAssignments() {
        return ResponseEntity.ok(officerDashboardService.getRecentAssignments());
    }

    @GetMapping("/trend")
    @PreAuthorize("hasRole('OFFICER')")
    public ResponseEntity<List<MonthlyCountDto>> getTrend(
            @RequestParam(defaultValue = "6")
            @Min(value = 1, message = "months must be at least 1")
            @Max(value = 24, message = "months must not exceed 24")
            int months
    ) {
        return ResponseEntity.ok(officerDashboardService.getTrend(months));
    }
}
