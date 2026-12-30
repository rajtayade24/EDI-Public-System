package com.projects.complaintManagementSystem.messaging;

import com.projects.complaintManagementSystem.config.RabbitMQConfig;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.messaging.dto.PushNotificationEvent;
import com.projects.complaintManagementSystem.repository.AuditLogRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.FcmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PushNotificationConsumer {

    private final FcmService fcmService;
    private final UserRepository userRepository;
    private final AuditLogRepository auditLogRepository;

    @RabbitListener(queues = RabbitMQConfig.NOTIFICATION_QUEUE)
    @Transactional
    public void consume(PushNotificationEvent event) {
        log.info("Received push notification event: {}", event);

        try {
            if (event == null) {
                return;
            }

            switch (event.getEventType().toUpperCase()) {
                case "COMPLAINT_CREATED" -> {
                    if (event.getUserId() != null) {
                        fcmService.sendToUser(event.getUserId(), event.getTitle(), event.getBody(), event.getData());
                    }
                }
                case "COMPLAINT_ASSIGNED", "COMPLAINT_STATUS_UPDATED", "COMPLAINT_RESOLVED", "COMPLAINT_DELETED" -> {
                    if (event.getUserId() != null) {
                        fcmService.sendToUser(event.getUserId(), event.getTitle(), event.getBody(), event.getData());
                    }
                    if (event.getOfficerId() != null) {
                        fcmService.sendToUser(event.getOfficerId(), event.getTitle(), event.getBody(), event.getData());
                    }
                }
                default -> log.warn("Unknown push notification event type: {}", event.getEventType());
            }

        } catch (Exception e) {
            log.error("FCM send failed for event={}", event, e);
        }
    }

    private void sendToUser(Long userId, PushNotificationEvent event) {
        User user = userRepository.findById(userId)
                .orElse(null);

        if (user == null) {
            log.warn("User not found for FCM push: {}", userId);
            return;
        }

        fcmService.sendToUser(
                user.getId(),
                event.getTitle(),
                event.getBody(),
                event.getData()
        );
    }
}