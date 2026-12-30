package com.projects.complaintManagementSystem.security;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.user.NotificationTestController;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NotificationTestController.class)
@Import({
        SecurityConfig.class,
        JwtAuthFilter.class,
        AuthUtil.class,
        AppConfig.class,
        GlobalExceptionHandler.class
})
@ActiveProfiles("dev")
@TestPropertySource(properties = {
        "jwt.secretkey=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF",
        "jwt.expirationMs=3600000",
        "app.cors.allowed-origins=http://localhost:5173"
})
class NotificationDevProfileWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthUtil authUtil;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private OAuth2SuccesssHandler oAuth2SuccesssHandler;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private NotificationService notificationService;

    private User citizenUser;
    private User superAdminUser;

    @BeforeEach
    void setUp() {
        citizenUser = User.builder()
                .id(1L)
                .firstName("Citizen")
                .lastName("User")
                .email("citizen@example.test")
                .mobile("9000000001")
                .password("encoded")
                .role(RoleType.CITIZEN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        superAdminUser = User.builder()
                .id(4L)
                .firstName("Super")
                .lastName("Admin")
                .email("super@example.test")
                .mobile("9000000004")
                .password("encoded")
                .role(RoleType.SUPER_ADMIN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(citizenUser));
        when(userRepository.findById(4L)).thenReturn(Optional.of(superAdminUser));
        when(notificationService.createAndSendToUser(any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(new NotificationResponseDto());
    }

    @Test
    void devNotificationRouteDeniesCitizenAndAllowsSuperAdmin() throws Exception {
        String citizenJwt = authUtil.generateToken(citizenUser);
        String superAdminJwt = authUtil.generateToken(superAdminUser);

        mockMvc.perform(post("/api/notifications/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Ping\",\"message\":\"Test\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/notifications/user/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Ping\",\"message\":\"Test\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminJwt))
                .andExpect(status().isOk());
    }
}
