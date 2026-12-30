package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.notification.MarkAllReadResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.entity.Notification;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.NotificationType;

import java.util.List;
import java.util.Map;

public interface NotificationService {

    NotificationResponseDto createAndSendToUser(User user,
                                     NotificationType type,
                                     String title,
                                     String message,
                                     String complaintPublicId,
                                     Long officerId,
                                     Map<String, Object> metadata);

    NotificationResponseDto createAndSendToOfficer(User officer,
                                        NotificationType type,
                                        String title,
                                        String message,
                                        String complaintPublicId,
                                        Map<String, Object> metadata);

    NotificationResponseDto createAndSendToAdmins(User admin,
                                       NotificationType type,
                                       String title,
                                       String message,
                                       Map<String, Object> metadata);

    List<NotificationResponseDto> getNotificationsForUser(Long userId);

    PagedResponse<NotificationResponseDto> getNotificationsForUserPaged(
            Long userId,
            Boolean unreadOnly,
            int page,
            int size,
            String sortBy,
            String sortDir);

    List<NotificationResponseDto> getUnreadNotificationsForUser(Long userId);

    NotificationResponseDto markAsRead(Long notificationId, Long userId);

    MarkAllReadResponseDto markAllAsRead(Long userId);

    long countUnreadNotifications(Long userId);

    NotificationResponseDto buildDto(Notification notification);
}