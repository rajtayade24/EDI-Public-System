package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.request.FcmTokenRequest;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.service.FcmService;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fcm")
@RequiredArgsConstructor
@Validated
@Tag(name = "Notifications", description = "Firebase Cloud Messaging (FCM) device token registration endpoints")
@SecurityRequirement(name = "bearerAuth")
public class FcmController {

    private final FcmService fcmService;
    private final UserService userService;

    @Operation(summary = "Register FCM device token", description = "Role: Authenticated.")
    @PostMapping("/register-token")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> registerToken(@Valid @RequestBody FcmTokenRequest request) {
        User currentUser = userService.getCurrentUser();
        fcmService.saveToken(currentUser.getId(), request.getToken(), request.getDeviceType());
        return ResponseEntity.ok("FCM token registered");
    }

    @DeleteMapping("/remove-token")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> removeToken(
            @RequestParam
            @NotBlank(message = "token is required")
            @Size(max = 512, message = "token must not exceed 512 characters")
            String token
    ) {
        fcmService.removeToken(token);
        return ResponseEntity.ok("FCM token removed");
    }
}
