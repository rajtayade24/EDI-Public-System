package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GeocodeRequestDto {

    @NotBlank(message = "address is required")
    @Size(max = 300, message = "address must not exceed 300 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String address;
}
