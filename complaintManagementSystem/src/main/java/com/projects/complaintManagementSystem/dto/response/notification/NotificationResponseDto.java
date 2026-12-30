package com.projects.complaintManagementSystem.dto.response.notification;

import com.projects.complaintManagementSystem.dto.response.common.ComplaintSummaryForNotificationDto;
import com.projects.complaintManagementSystem.enums.NotificationType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponseDto {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private Boolean readStatus;
    private String metadataJson;
    private Long officerId;
    private ComplaintSummaryForNotificationDto complaint;
    //    private String actionUrl;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

}
