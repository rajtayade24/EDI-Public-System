package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Login request payload accepting email address or 10-digit mobile number")
public class LoginRequest {

    @Schema(description = "Registered email address or mobile number", example = "citizen@example.test")
    @NotBlank(message = "identifier is required")
    @Size(max = 254, message = "identifier must not exceed 254 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String identifier;

    @Schema(description = "User account password", example = "DemoPass#123")
    @NotBlank(message = "password is required")
    @Size(max = 100, message = "password must not exceed 100 characters")
    private String password;
}
