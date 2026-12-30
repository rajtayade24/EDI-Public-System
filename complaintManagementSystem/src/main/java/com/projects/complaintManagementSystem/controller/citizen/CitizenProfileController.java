package com.projects.complaintManagementSystem.controller.citizen;

import com.projects.complaintManagementSystem.dto.request.CitizenProfileUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.user.CitizenProfileResponseDto;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Citizen self-service profile endpoints enforcing a strict field allowlist on updates.
 */
@RestController
@RequestMapping("/api/citizen/profile")
@RequiredArgsConstructor
@Tag(name = "Citizen", description = "Citizen self-service profile endpoints")
@SecurityRequirement(name = "bearerAuth")
public class CitizenProfileController {

    private final UserService userService;

    @Operation(summary = "Get citizen profile", description = "Role: CITIZEN.")
    @GetMapping
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<CitizenProfileResponseDto> getProfile() {
        return ResponseEntity.ok(userService.getCitizenProfile());
    }

    @Operation(summary = "Update allowlisted citizen profile fields", description = "Role: CITIZEN.")
    @PatchMapping
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<CitizenProfileResponseDto> updateProfile(
            @Valid @RequestBody CitizenProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateCitizenProfile(request));
    }
}
