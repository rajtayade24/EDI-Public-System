package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOfficerRequest {

    @NotNull(message = "officerId is required")
    private Long officerId;

    @NotBlank(message = "employeeId is required")
    @Size(max = 50, message = "employeeId must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String employeeId;

    @Email(message = "officialEmail must be a valid email address")
    @Size(max = 254, message = "officialEmail must not exceed 254 characters")
    private String officialEmail;

    @Size(max = 16, message = "officeMobile must not exceed 16 characters")
    @Pattern(regexp = "^[+0-9\\s-]*$", message = "officeMobile must be a valid phone number")
    private String officeMobile;

    @NotBlank(message = "designation is required")
    @Size(max = 100, message = "designation must not exceed 100 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String designation;

    @Size(max = 255, message = "officeAddress must not exceed 255 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String officeAddress;

    private LocalDateTime joiningDate;

    private LocalDateTime lastLoginAt;

    @Size(max = 100, message = "accessScope must not exceed 100 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String accessScope;
}
