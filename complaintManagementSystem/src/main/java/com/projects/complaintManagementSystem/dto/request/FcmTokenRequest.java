package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class FcmTokenRequest {

    @NotBlank(message = "token is required")
    @Size(max = 512, message = "token must not exceed 512 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String token;

    @Size(max = 30, message = "deviceType must not exceed 30 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]*$", message = "deviceType contains unsupported characters")
    private String deviceType; // WEB, ANDROID, IOS
}
