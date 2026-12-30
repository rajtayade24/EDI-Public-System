package com.projects.complaintManagementSystem.dto;

import com.projects.complaintManagementSystem.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private String id;
    private NotificationType type;
    private String title;
    private String message;

    private Long userId;
    private String complaintId;
    private Long officerId;

    private Map<String, Object> metadata;

    private LocalDateTime createdAt;
}