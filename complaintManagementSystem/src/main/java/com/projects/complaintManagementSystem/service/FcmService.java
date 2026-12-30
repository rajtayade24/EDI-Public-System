package com.projects.complaintManagementSystem.service;

import com.google.firebase.messaging.*;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.entity.UserFcmToken;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.repository.UserFcmTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FcmService {

    private final FirebaseMessaging firebaseMessaging;
    private final UserFcmTokenRepository userFcmTokenRepository;
    private final UserService userService;
    private final AuditLogService auditLogService;

    public void saveToken(Long userId, String token, String deviceType) {
        UserFcmToken existing = userFcmTokenRepository.findByToken(token).orElse(null);

        if (existing == null) {
            existing = UserFcmToken.builder()
                    .userId(userId)
                    .token(token)
                    .deviceType(deviceType)
                    .active(true)
                    .build();
        } else {
            existing.setUserId(userId);
            existing.setDeviceType(deviceType);
            existing.setActive(true);
        }

        userFcmTokenRepository.save(existing);
    }

    @Transactional
    public void removeToken(String token) {
        User currentUser = userService.getCurrentUser();
        UserFcmToken existing = userFcmTokenRepository.findByToken(token).orElse(null);
        if (existing == null) {
            return;
        }
        if (!existing.getUserId().equals(currentUser.getId()) && currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("You cannot remove another user's FCM token");
        }
        userFcmTokenRepository.deleteByToken(token);
    }

    public void sendToUser(Long userId, String title, String body, Map<String, String> data) {

        log.info("Sending FCM to user {}", userId);
        List<UserFcmToken> tokens = userFcmTokenRepository.findByUserIdAndActiveTrue(userId);

        log.info("Found {} tokens", tokens.size());

        for (UserFcmToken userToken : tokens) {
            sendToToken(userToken.getToken(), title, body, data);
        }
    }

    public void sendToToken(String token, String title, String body, Map<String, String> data) {
        Notification notification = Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build();

        Message.Builder builder = Message.builder()
                .setToken(token)
                .setNotification(notification);

        if (data != null && !data.isEmpty()) {
            builder.putAllData(new HashMap<>(data));
        }

        try {
            firebaseMessaging.send(builder.build());
            log.debug("FCM notification dispatched");

            auditLogService.logAudit(
                    userService.getCurrentUser(),
                    ActionType.SEND_NOTIFICATION,
                    EntityNameType.NOTIFICATION,
                    null,
                    null,
                    title,
                    "Push notification sent"
            );

        } catch (FirebaseMessagingException e) {
            log.warn("Failed to push FCM notification: {}", e.getMessagingErrorCode());
            throw new RuntimeException("Failed to send FCM message", e);
        }
    }

    public void sendToTopic(String topic, String title, String body, Map<String, String> data) {
        Notification notification = Notification.builder()
                .setTitle(title)
                .setBody(body)
                .build();

        Message.Builder builder = Message.builder()
                .setTopic(topic)
                .setNotification(notification);

        if (data != null && !data.isEmpty()) {
            builder.putAllData(new HashMap<>(data));
        }

        try {
            firebaseMessaging.send(builder.build());
        } catch (FirebaseMessagingException e) {
            throw new RuntimeException("Failed to send FCM topic message", e);
        }
    }
}