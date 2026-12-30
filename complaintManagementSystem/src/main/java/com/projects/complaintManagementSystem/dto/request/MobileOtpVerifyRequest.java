package com.projects.complaintManagementSystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MobileOtpVerifyRequest {

    @NotBlank(message = "mobile is required")
    @Size(min = 10, max = 16, message = "mobile must be between 10 and 16 characters")
    @Pattern(regexp = "^[+0-9\\s-]{10,16}$", message = "must be a valid mobile number")
    private String mobile;

    @NotBlank(message = "otp is required")
    @Size(min = 4, max = 10, message = "otp must be between 4 and 10 digits")
    @Pattern(regexp = "^[0-9]{4,10}$", message = "otp must contain digits only")
    private String otp;
}
