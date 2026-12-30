package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.request.GeocodeRequestDto;
import com.projects.complaintManagementSystem.dto.response.googleMap.DistanceResponseDto;
import com.projects.complaintManagementSystem.dto.response.googleMap.GeoLocationResponseDto;
import com.projects.complaintManagementSystem.service.GoogleMapsService;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maps")
@RequiredArgsConstructor
@Validated
@Tag(name = "Integrations", description = "Geocoding, reverse-geocoding, and distance helper endpoints")
@SecurityRequirement(name = "bearerAuth")
public class GoogleMapsController {

    private final GoogleMapsService googleMapsService;

    @Operation(summary = "Geocode street address to coordinates", description = "Role: Authenticated.")
    @PostMapping("/geocode")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GeoLocationResponseDto> geocode(@Valid @RequestBody GeocodeRequestDto request) {
        return ResponseEntity.ok(googleMapsService.geocodeAddress(request.getAddress()));
    }

    @GetMapping("/reverse-geocode")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GeoLocationResponseDto> reverseGeocode(
            @RequestParam
            @NotNull(message = "latitude is required")
            @DecimalMin(value = "-90.0", message = "latitude must be >= -90")
            @DecimalMax(value = "90.0", message = "latitude must be <= 90")
            Double latitude,
            @RequestParam
            @NotNull(message = "longitude is required")
            @DecimalMin(value = "-180.0", message = "longitude must be >= -180")
            @DecimalMax(value = "180.0", message = "longitude must be <= 180")
            Double longitude
    ) {
        return ResponseEntity.ok(googleMapsService.reverseGeocode(latitude, longitude));
    }

    @GetMapping("/distance")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DistanceResponseDto> getDistance(
            @RequestParam
            @NotBlank(message = "origin is required")
            @Size(max = 255, message = "origin must not exceed 255 characters")
            @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
            String origin,
            @RequestParam
            @NotBlank(message = "destination is required")
            @Size(max = 255, message = "destination must not exceed 255 characters")
            @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
            String destination
    ) {
        return ResponseEntity.ok(googleMapsService.getDistance(origin, destination));
    }
}
