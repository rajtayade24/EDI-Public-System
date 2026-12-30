package com.projects.complaintManagementSystem.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintSummaryForNotificationDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.notification.MarkAllReadResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.Notification;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.NotificationType;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.NotificationRepository;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final ComplaintRepository complaintRepository;
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public NotificationResponseDto createAndSendToUser(User user,
                                                       NotificationType type,
                                                       String title,
                                                       String message,
                                                       String complaintPublicId,
                                                       Long officerId,
                                                       Map<String, Object> metadata) {

        Complaint complaint = null;
        if (complaintPublicId != null) {
            complaint = complaintRepository.findByComplaintId(complaintPublicId)
                    .orElseThrow(() -> new RuntimeException("Complaint not found"));
        }

        Notification notification = Notification.builder()
                .type(type)
                .title(title)
                .message(message)
                .user(user)
                .complaint(complaint)
                .officerId(officerId)
                .metadataJson(toJson(metadata))
                .readStatus(false)
                .build();

        Notification saved = notificationRepository.save(notification);

        log.debug("Dispatching websocket notification to user");
        // Live push to frontend
        NotificationResponseDto notificationResponseDto = buildDto(saved);

        messagingTemplate.convertAndSend(
                "/topic/users/" + user.getId(),
                notificationResponseDto);

        return notificationResponseDto;
    }

    @Override
    @Transactional
    public NotificationResponseDto createAndSendToOfficer(User officer,
                                                          NotificationType type,
                                                          String title,
                                                          String message,
                                                          String complaintPublicId,
                                                          Map<String, Object> metadata) {

        Complaint complaint = null;
        if (complaintPublicId != null) {
            complaint = complaintRepository.findByComplaintId(complaintPublicId)
                    .orElseThrow(() -> new RuntimeException("Complaint not found"));
        }

        Notification notification = Notification.builder()
                .type(type)
                .title(title)
                .message(message)
                .user(officer)
                .complaint(complaint)
                .officerId(officer.getId())
                .metadataJson(toJson(metadata))
                .readStatus(false)
                .build();

        Notification saved = notificationRepository.save(notification);

        NotificationResponseDto notificationResponseDto = buildDto(saved);
        log.debug("Dispatching websocket notification to officer");
        messagingTemplate.convertAndSend(
                "/topic/users/" + officer.getId(),
                notificationResponseDto);

        return notificationResponseDto;
    }

    @Override
    @Transactional
    public NotificationResponseDto createAndSendToAdmins(User admin,
                                                         NotificationType type,
                                                         String title,
                                                         String message,
                                                         Map<String, Object> metadata) {
        Notification notification = Notification.builder()
                .type(type)
                .title(title)
                .message(message)
                .user(admin)
                .metadataJson(toJson(metadata))
                .readStatus(false)
                .build();

        Notification saved = notificationRepository.save(notification);

        log.debug("Dispatching websocket notification to admin");

        NotificationResponseDto notificationResponseDto = buildDto(saved);

        messagingTemplate.convertAndSend(
                "/topic/users/" + admin.getId(),
                notificationResponseDto);

        return notificationResponseDto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getNotificationsForUser(Long userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::buildDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponseDto> getNotificationsForUserPaged(
            Long userId,
            Boolean unreadOnly,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.NOTIFICATION_SORT_FIELDS, "createdAt"
        );
        Page<Notification> notificationPage = Boolean.TRUE.equals(unreadOnly)
                ? notificationRepository.findByUserIdAndReadStatusFalse(userId, pageable)
                : notificationRepository.findByUserId(userId, pageable);
        return PagedResponse.from(notificationPage.map(this::buildDto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponseDto> getUnreadNotificationsForUser(Long userId) {
        return notificationRepository
                .findByUserIdAndReadStatusFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::buildDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnreadNotifications(Long userId) {
        return notificationRepository.countByUserIdAndReadStatusFalse(userId);
    }

    @Override
    @Transactional
    public NotificationResponseDto markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        notification.setReadStatus(true);
        notification.setReadAt(LocalDateTime.now());

        return buildDto(
                notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public MarkAllReadResponseDto markAllAsRead(Long userId) {
        int updated = notificationRepository.markAllAsReadByUserId(userId, LocalDateTime.now());
        long remainingUnread = notificationRepository.countByUserIdAndReadStatusFalse(userId);
        return MarkAllReadResponseDto.builder()
                .updatedCount(updated)
                .unreadCount(remainingUnread)
                .build();
    }

    @Override
    public NotificationResponseDto buildDto(Notification notification) {

        Complaint complaint = notification.getComplaint();

        ComplaintSummaryForNotificationDto complaintSummary = complaint == null
                ? null
                : ComplaintSummaryForNotificationDto.builder()
                .complaintId(complaint.getComplaintId())
                .title(complaint.getTitle())
                .status(complaint.getStatus().name())
                .build();
        
        return NotificationResponseDto.builder()
                .id(notification.getId())
                .type(notification.getType())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .readStatus(notification.isReadStatus())
                .complaint(complaintSummary)
                // .actionUrl(notification.getActionUrl())
                .createdAt(notification.getCreatedAt())
                .readAt(notification.getReadAt())
                .build();
    }

    private String toJson(Map<String, Object> metadata) {
        if (metadata == null || metadata.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(metadata);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert notification metadata to JSON", e);
        }
    }
}