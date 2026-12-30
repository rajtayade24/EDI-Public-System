package com.projects.complaintManagementSystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailOtpVerifyRequest {

    @NotBlank(message = "email is required")
    @Email(message = "must be a valid email address")
    @Size(max = 254, message = "email must not exceed 254 characters")
    private String email;

    @NotBlank(message = "otp is required")
    @Size(min = 4, max = 10, message = "otp must be between 4 and 10 digits")
    @Pattern(regexp = "^[0-9]{4,10}$", message = "otp must contain digits only")
    private String otp;
}
