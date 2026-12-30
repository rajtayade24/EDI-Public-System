package com.projects.complaintManagementSystem.dto.response.auth;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpResponseDto {
    private boolean success;
    private String message;
}
