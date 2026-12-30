package com.projects.complaintManagementSystem.security;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.admin.AdminOfficersController;
import com.projects.complaintManagementSystem.controller.citizen.CitizenDashboardController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminUserController;
import com.projects.complaintManagementSystem.controller.user.FeedbackController;
import com.projects.complaintManagementSystem.controller.user.NotificationTestController;
import com.projects.complaintManagementSystem.dto.response.ComplaintPageSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.CitizenDashboardSummaryResponse;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.CitizenDashboardService;
import com.projects.complaintManagementSystem.service.FeedbackService;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CitizenDashboardController.class,
        AdminOfficersController.class,
        SuperAdminUserController.class,
        FeedbackController.class,
        NotificationTestController.class
})
@Import({
        SecurityConfig.class,
        JwtAuthFilter.class,
        AuthUtil.class,
        AppConfig.class,
        GlobalExceptionHandler.class
})
@ActiveProfiles("prod")
@TestPropertySource(properties = {
        "jwt.secretkey=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF",
        "jwt.expirationMs=3600000",
        "app.cors.allowed-origins=http://localhost:5173"
})
class SecurityHardeningWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private OAuth2SuccesssHandler oAuth2SuccesssHandler;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private CitizenDashboardService citizenDashboardService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private FeedbackService feedbackService;

    @MockitoBean
    private NotificationService notificationService;

    private User citizenUser;
    private User officerUser;
    private User deptAdminUser;
    private User superAdminUser;

    @BeforeEach
    void setUp() {
        citizenUser = buildUser(1L, RoleType.CITIZEN, "citizen@example.test");
        officerUser = buildUser(2L, RoleType.OFFICER, "officer@example.test");
        deptAdminUser = buildUser(3L, RoleType.DEPARTMENT_ADMIN, "admin@example.test");
        superAdminUser = buildUser(4L, RoleType.SUPER_ADMIN, "super@example.test");

        when(userRepository.findById(1L)).thenReturn(Optional.of(citizenUser));
        when(userRepository.findById(2L)).thenReturn(Optional.of(officerUser));
        when(userRepository.findById(3L)).thenReturn(Optional.of(deptAdminUser));
        when(userRepository.findById(4L)).thenReturn(Optional.of(superAdminUser));

        when(citizenDashboardService.getSummary()).thenReturn(CitizenDashboardSummaryResponse.builder().build());
        when(citizenDashboardService.getComplaintSummary()).thenReturn(ComplaintPageSummaryResponse.builder().build());
        when(userService.getOfficersOfCurrentAdminDepartment(any(), any(), anyInt(), anyInt(), any(), any()))
                .thenReturn(Page.empty());
        when(userService.getUsers(any(), any(), any())).thenReturn(Page.empty());
        when(feedbackService.getAllFeedbacks()).thenReturn(List.of());
    }

    @Test
    void anonymousRequestToProtectedEndpointReturns401() throws Exception {
        mockMvc.perform(get("/api/super-admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statusCode").value("UNAUTHORIZED"));
    }

    @Test
    void invalidJwtTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/citizen/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.statusCode").value("UNAUTHORIZED"));
    }

    @Test
    void authenticatedWrongRoleReturns403() throws Exception {
        String citizenJwt = authUtil.generateToken(citizenUser);
        String officerJwt = authUtil.generateToken(officerUser);

        mockMvc.perform(get("/api/super-admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.statusCode").value("FORBIDDEN"));

        mockMvc.perform(get("/api/feedback")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerJwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/officers/my-department")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerJwt))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/citizen/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerJwt))
                .andExpect(status().isForbidden());
    }

    @Test
    void fixedMultiRoleHasAnyRoleExpressionsPermitAuthorizedRoles() throws Exception {
        String officerJwt = authUtil.generateToken(officerUser);
        String deptAdminJwt = authUtil.generateToken(deptAdminUser);

        mockMvc.perform(get("/api/citizen/dashboard/mini-summary")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerJwt))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/officers/my-department")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + deptAdminJwt))
                .andExpect(status().isOk());
    }

    @Test
    void superAdminAllowedWhereIntended() throws Exception {
        String superAdminJwt = authUtil.generateToken(superAdminUser);

        mockMvc.perform(get("/api/super-admin/users")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminJwt))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/feedback")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminJwt))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/officers/my-department")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminJwt))
                .andExpect(status().isOk());
    }

    @Test
    void unsupportedSortFieldReturns400() throws Exception {
        String superAdminJwt = authUtil.generateToken(superAdminUser);

        mockMvc.perform(get("/api/super-admin/users")
                        .param("sortBy", "password")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminJwt))
                .andExpect(status().isBadRequest());
    }

    @Test
    void notificationTestControllerUnavailableOutsideDevProfile() throws Exception {
        assertThat(applicationContext.getBeansOfType(NotificationTestController.class)).isEmpty();

        String superAdminJwt = authUtil.generateToken(superAdminUser);
        int status = mockMvc.perform(post("/api/notifications/user/1")
                        .contentType("application/json")
                        .content("{\"title\":\"test\"}")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminJwt))
                .andReturn()
                .getResponse()
                .getStatus();

        assertThat(status).isNotIn(200, 201);
    }

    @Test
    void corsAllowsConfiguredOriginAndRejectsUntrustedOrigin() throws Exception {
        mockMvc.perform(options("/api/super-admin/users")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));

        mockMvc.perform(options("/api/super-admin/users")
                        .header(HttpHeaders.ORIGIN, "https://untrusted.example.invalid")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    private User buildUser(Long id, RoleType role, String email) {
        return User.builder()
                .id(id)
                .firstName("Test")
                .lastName(role.name())
                .email(email)
                .mobile("900000000" + id)
                .password("encoded-password")
                .role(role)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
    }
}
