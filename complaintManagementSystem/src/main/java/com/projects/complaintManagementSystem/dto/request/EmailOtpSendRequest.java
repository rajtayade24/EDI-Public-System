package com.projects.complaintManagementSystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailOtpSendRequest {

    @NotBlank(message = "email is required")
    @Email(message = "must be a valid email address")
    @Size(max = 254, message = "email must not exceed 254 characters")
    private String email;
}
