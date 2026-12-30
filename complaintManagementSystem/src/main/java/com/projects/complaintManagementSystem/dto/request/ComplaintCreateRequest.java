package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Complaint submission metadata bound alongside optional multipart image")
public class ComplaintCreateRequest {

    @Schema(description = "Detailed description of the civic grievance", example = "Streetlight near Ward 4 community hall has been out for 3 days")
    @NotBlank(message = "complaint_text is required")
    @Size(min = 5, max = 3000, message = "complaint_text must be between 5 and 3000 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String complaintText;

    @Schema(description = "Optional civic category hint", example = "ELECTRICITY")
    @Size(max = 50, message = "category must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String category;

    @Schema(description = "Latitude coordinate", example = "18.5204")
    @DecimalMin(value = "-90.0", message = "latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "latitude must be <= 90")
    private Double latitude;

    @Schema(description = "Longitude coordinate", example = "73.8567")
    @DecimalMin(value = "-180.0", message = "longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "longitude must be <= 180")
    private Double longitude;

    @Schema(description = "Landmark or street address hint", example = "Near Civic Market Gate 2")
    @Size(max = 255, message = "location_hint must not exceed 255 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String locationHint;
}
