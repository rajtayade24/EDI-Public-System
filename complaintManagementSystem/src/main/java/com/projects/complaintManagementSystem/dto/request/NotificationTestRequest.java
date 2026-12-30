package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTestRequest {

    @NotBlank(message = "title is required")
    @Size(max = 150, message = "title must not exceed 150 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String title = "New Notification";

    @NotBlank(message = "message is required")
    @Size(max = 500, message = "message must not exceed 500 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String message = "You have a new update.";

    @Size(max = 64, message = "complaintId must not exceed 64 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]*$", message = "complaintId contains unsupported characters")
    private String complaintId;

    private Map<String, Object> metadata;
}
