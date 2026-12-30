package com.projects.complaintManagementSystem.controller.citizen;

import com.projects.complaintManagementSystem.dto.response.ComplaintPageSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.ComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.CitizenDashboardSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.service.CitizenDashboardService;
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
@RequestMapping("/api/citizen/dashboard")
@RequiredArgsConstructor
@Validated
@Tag(name = "Citizen", description = "Citizen dashboard summary, recent complaints, and monthly trend")
@SecurityRequirement(name = "bearerAuth")
public class CitizenDashboardController {

    private final CitizenDashboardService citizenDashboardService;

    @Operation(summary = "Get citizen dashboard summary", description = "Role: CITIZEN.")
    @GetMapping("/summary")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<CitizenDashboardSummaryResponse> getSummary() {
        return ResponseEntity.ok(citizenDashboardService.getSummary());
    }

    @GetMapping("/recent-complaints")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<ComplaintListItemDto>> getRecentComplaints() {
        return ResponseEntity.ok(citizenDashboardService.getRecentComplaints());
    }

    @GetMapping("/trend")
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<List<MonthlyCountDto>> getTrend(
            @RequestParam(defaultValue = "6")
            @Min(value = 1, message = "months must be at least 1")
            @Max(value = 24, message = "months must not exceed 24")
            int months
    ) {
        return ResponseEntity.ok(citizenDashboardService.getTrend(months));
    }

    @GetMapping("/mini-summary")
    @PreAuthorize("hasAnyRole('CITIZEN', 'OFFICER', 'DEPARTMENT_ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ComplaintPageSummaryResponse> getComplaintSummary() {
        return ResponseEntity.ok(citizenDashboardService.getComplaintSummary());
    }
}
