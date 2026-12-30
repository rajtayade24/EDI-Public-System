package com.projects.complaintManagementSystem.dto.response.notification;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFcmTokenResponseDto {
    private Long id;
    private Long userId;
    private String deviceType;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
