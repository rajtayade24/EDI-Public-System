package com.projects.complaintManagementSystem.security;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.admin.AdminOfficersController;
import com.projects.complaintManagementSystem.controller.superAdmin.AuditLogController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminDashboardController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminEscalationController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminOfficerController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminSlaPolicyController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminSystemController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminUserController;
import com.projects.complaintManagementSystem.dto.response.common.PageMetadataDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.CrossDepartmentAnalyticsResponseDto;
import com.projects.complaintManagementSystem.dto.response.department.SlaPolicyResponseDto;
import com.projects.complaintManagementSystem.dto.response.system.SystemHealthResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.OfficerResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserDto;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.DepartmentService;
import com.projects.complaintManagementSystem.service.EscalationMonitorService;
import com.projects.complaintManagementSystem.service.SlaPolicyService;
import com.projects.complaintManagementSystem.service.SuperAdminDashboardService;
import com.projects.complaintManagementSystem.service.SystemHealthService;
import com.projects.complaintManagementSystem.service.UserService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        SuperAdminUserController.class,
        SuperAdminOfficerController.class,
        AdminOfficersController.class,
        SuperAdminSlaPolicyController.class,
        SuperAdminEscalationController.class,
        SuperAdminDashboardController.class,
        AuditLogController.class,
        SuperAdminSystemController.class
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
class SuperAdminPhase7WebMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AuthUtil authUtil;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;
    @MockitoBean private UserService userService;
    @MockitoBean private DepartmentService departmentService;
    @MockitoBean private ComplaintAssignmentService complaintAssignmentService;
    @MockitoBean private SlaPolicyService slaPolicyService;
    @MockitoBean private EscalationMonitorService escalationMonitorService;
    @MockitoBean private SuperAdminDashboardService superAdminDashboardService;
    @MockitoBean private AuditLogService auditLogService;
    @MockitoBean private SystemHealthService systemHealthService;

    private String adminToken;
    private String superAdminToken;

    @BeforeEach
    void setUp() {
        Department water = Department.builder().id(10L).name("Water").build();
        User deptAdmin = buildUser(2L, RoleType.DEPARTMENT_ADMIN, water);
        User superAdmin = buildUser(1L, RoleType.SUPER_ADMIN, null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(userRepository.findById(2L)).thenReturn(Optional.of(deptAdmin));

        superAdminToken = authUtil.generateToken(superAdmin);
        adminToken = authUtil.generateToken(deptAdmin);
    }

    @Test
    void nonSuperAdminBlockedFromGlobalAdminAndSystemEndpoints() throws Exception {
        mockMvc.perform(get("/api/super-admin/system/health")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/super-admin/system/health")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/super-admin/users/5/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\",\"reason\":\"Policy\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/super-admin/officers/4/department")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetDepartmentId\":20,\"reason\":\"Transfer\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/super-admin/sla-policies")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departmentId\":10,\"priority\":\"HIGH\",\"dueHours\":24,\"escalationHours\":12}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/super-admin/logs/export?from=2026-01-01T00:00:00&to=2026-01-07T00:00:00")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void superAdminEndpointsValidateAndReturnStructuredDtos() throws Exception {
        UserDto userDto = new UserDto();
        userDto.setId(5L);
        userDto.setAccountStatusType(AccountStatusType.BLOCKED);
        when(userService.updateUserAccountStatus(eq(5L), any())).thenReturn(userDto);
        mockMvc.perform(patch("/api/super-admin/users/5/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BLOCKED\",\"reason\":\"Violation\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatusType").value("BLOCKED"));

        when(userService.updateOfficerAccountStatus(eq(4L), any()))
                .thenReturn(OfficerResponseDto.builder().id(4L).accountStatus("BUSY").build());
        mockMvc.perform(patch("/api/admin/officers/4/status")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"BUSY\",\"reason\":\"Leave\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("BUSY"));

        when(userService.transferOfficerDepartment(eq(4L), any()))
                .thenReturn(OfficerResponseDto.builder().id(4L).departmentName("Roads").build());
        mockMvc.perform(patch("/api/super-admin/officers/4/department")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetDepartmentId\":20,\"reason\":\"Staff balancing\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentName").value("Roads"));

        // Invalid SLA escalationHours > dueHours rejected cleanly
        mockMvc.perform(post("/api/super-admin/sla-policies")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departmentId\":10,\"priority\":\"HIGH\",\"dueHours\":12,\"escalationHours\":24}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(slaPolicyService.createSlaPolicy(any()))
                .thenReturn(SlaPolicyResponseDto.builder().id(3L).priority(PriorityType.HIGH).dueHours(24).escalationHours(12).active(true).build());
        mockMvc.perform(post("/api/super-admin/sla-policies")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departmentId\":10,\"priority\":\"HIGH\",\"dueHours\":24,\"escalationHours\":12}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dueHours").value(24));

        when(escalationMonitorService.getEscalations(any(), any(), any(), any(), any(), any(), any(), any(Integer.class), any(Integer.class), any(), any()))
                .thenReturn(PagedResponse.<com.projects.complaintManagementSystem.dto.response.complaint.EscalationMonitorItemDto>builder()
                        .content(List.of())
                        .page(PageMetadataDto.builder().number(0).size(20).totalElements(0).totalPages(0).first(true).last(true).empty(true).build())
                        .build());
        mockMvc.perform(get("/api/super-admin/escalations?level=LEVEL_2")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(0));

        when(superAdminDashboardService.getCrossDepartmentAnalytics(any(), any()))
                .thenReturn(CrossDepartmentAnalyticsResponseDto.builder().totalDepartments(2).totalComplaints(5).build());
        mockMvc.perform(get("/api/super-admin/dashboard/cross-department-analytics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDepartments").value(2));

        when(auditLogService.exportLogsCsv(any(), any(), any(), any(), any(), any()))
                .thenReturn("id,createdAt\n");
        mockMvc.perform(get("/api/super-admin/logs/export?from=2026-01-01T00:00:00&to=2026-01-07T00:00:00")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit-logs.csv\""));

        when(systemHealthService.getSystemHealth()).thenReturn(SystemHealthResponseDto.builder()
                .overallStatus("UP")
                .checkedAt(LocalDateTime.now())
                .dependencies(Map.of("database", SystemHealthResponseDto.DependencyHealthDto.builder()
                        .status("UP").detail("Connected").responseTimeMs(2L).build()))
                .build());
        mockMvc.perform(get("/api/super-admin/system/health")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superAdminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallStatus").value("UP"))
                .andExpect(jsonPath("$.dependencies.database.status").value("UP"));
    }

    private User buildUser(Long id, RoleType role, Department dept) {
        return User.builder()
                .id(id)
                .firstName("Test")
                .lastName(role.name())
                .email("u" + id + "@example.test")
                .mobile("900000000" + id)
                .password("enc")
                .role(role)
                .department(dept)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
    }
}
