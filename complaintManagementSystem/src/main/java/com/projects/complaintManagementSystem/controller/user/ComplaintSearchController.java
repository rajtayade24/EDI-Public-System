package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintSearchResultDto;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Validated
@Tag(name = "Citizen", description = "Role-scoped complaint search endpoint")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintSearchController {

    private final ComplaintSearchService complaintSearchService;

    @Operation(summary = "Search complaints", description = "Role: Authenticated (results filtered by caller role/ownership).")
    @GetMapping("/complaints")
    @PreAuthorize("isAuthenticated()")
    public Page<ComplaintSearchResultDto> searchComplaints(
            @RequestParam(value = "q", defaultValue = "")
            @Size(max = 200, message = "q must not exceed 200 characters")
            @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
            String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return complaintSearchService.search(
                q,
                PageRequest.of(PageableSupport.clampPage(page), PageableSupport.clampSize(size))
        );
    }
}
