package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.request.NotificationTestRequest;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.NotificationType;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Profile("dev")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class NotificationTestController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @PostMapping("/user/{userId}")
    public ResponseEntity<NotificationResponseDto> sendUserNotification(
            @PathVariable Long userId,
            @Valid @RequestBody NotificationTestRequest body) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        NotificationResponseDto dto = notificationService.createAndSendToUser(
                user,
                NotificationType.SYSTEM,
                body.getTitle(),
                body.getMessage(),
                body.getComplaintId(),
                null,
                body.getMetadata() != null ? body.getMetadata() : Map.of()
        );

        return ResponseEntity.ok(dto);
    }

    @PostMapping("/officer/{officerId}")
    public ResponseEntity<NotificationResponseDto> sendOfficerNotification(
            @PathVariable Long officerId,
            @Valid @RequestBody NotificationTestRequest body) {

        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));

        NotificationResponseDto dto = notificationService.createAndSendToOfficer(
                officer,
                NotificationType.COMPLAINT_ASSIGNED,
                body.getTitle(),
                body.getMessage(),
                body.getComplaintId(),
                body.getMetadata() != null ? body.getMetadata() : Map.of()
        );

        return ResponseEntity.ok(dto);
    }
}
