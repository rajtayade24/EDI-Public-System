package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.notification.MarkAllReadResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Validated
@Tag(name = "Notifications", description = "In-app notification inbox, unread counters, and read-state management")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    @Operation(summary = "List user notifications (paginated)", description = "Role: Authenticated user's own notifications.")
    @GetMapping
    public ResponseEntity<PagedResponse<NotificationResponseDto>> getNotificationsPaged(
            @RequestParam(required = false) Boolean unreadOnly,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "size must be >= 1") @Max(value = 100, message = "size must be <= 100") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        User currentUser = userService.getCurrentUser();
        return ResponseEntity.ok(
                notificationService.getNotificationsForUserPaged(
                        currentUser.getId(), unreadOnly, page, size, sortBy, sortDir
                )
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<NotificationResponseDto>> getMyNotifications() {

        User currentUser = userService.getCurrentUser();

        return ResponseEntity.ok(
                notificationService.getNotificationsForUser(currentUser.getId())
        );
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponseDto>> getUnreadNotifications() {

        User currentUser = userService.getCurrentUser();

        return ResponseEntity.ok(
                notificationService.getUnreadNotificationsForUser(currentUser.getId())
        );
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {

        User currentUser = userService.getCurrentUser();

        return ResponseEntity.ok(
                notificationService.countUnreadNotifications(currentUser.getId())
        );
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<NotificationResponseDto> markAsRead(
            @PathVariable Long id
    ) {

        User currentUser = userService.getCurrentUser();

        return ResponseEntity.ok(
                notificationService.markAsRead(id, currentUser.getId())
        );
    }

    @RequestMapping(value = "/read-all", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<MarkAllReadResponseDto> markAllAsRead() {
        User currentUser = userService.getCurrentUser();
        return ResponseEntity.ok(notificationService.markAllAsRead(currentUser.getId()));
    }
}