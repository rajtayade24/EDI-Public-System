package com.projects.complaintManagementSystem.security;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.admin.AdminComplaintController;
import com.projects.complaintManagementSystem.controller.admin.AdminDashboardController;
import com.projects.complaintManagementSystem.controller.officer.OfficerComplaintController;
import com.projects.complaintManagementSystem.controller.officer.OfficerDashboardController;
import com.projects.complaintManagementSystem.dto.response.complaint.BulkAssignResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.DepartmentAdminComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationResponseDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentPerformanceReportDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerWorkloadSummaryDto;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.ComplaintService;
import com.projects.complaintManagementSystem.service.DepartmentAdminDashboardService;
import com.projects.complaintManagementSystem.service.OfficerDashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        OfficerComplaintController.class,
        OfficerDashboardController.class,
        AdminComplaintController.class,
        AdminDashboardController.class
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
class OfficerAdminPhase6WebMvcTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AuthUtil authUtil;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;
    @MockitoBean private ComplaintService complaintService;
    @MockitoBean private ComplaintAssignmentService complaintAssignmentService;
    @MockitoBean private OfficerDashboardService officerDashboardService;
    @MockitoBean private DepartmentAdminDashboardService departmentAdminDashboardService;

    private String citizenToken;
    private String officerToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        Department water = Department.builder().id(10L).name("Water").build();
        User citizen = buildUser(1L, RoleType.CITIZEN, null);
        User officer = buildUser(2L, RoleType.OFFICER, water);
        User admin = buildUser(3L, RoleType.DEPARTMENT_ADMIN, water);

        when(userRepository.findById(1L)).thenReturn(Optional.of(citizen));
        when(userRepository.findById(2L)).thenReturn(Optional.of(officer));
        when(userRepository.findById(3L)).thenReturn(Optional.of(admin));

        citizenToken = authUtil.generateToken(citizen);
        officerToken = authUtil.generateToken(officer);
        adminToken = authUtil.generateToken(admin);
    }

    @Test
    void roleGuardsRejectUnauthorizedUsersOnOfficerAndAdminWorkflows() throws Exception {
        mockMvc.perform(get("/api/officer/dashboard/workload")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/dashboard/performance")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/officer/dashboard/workload")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/complaints/bulk-assign")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"complaintId\":\"CMP-1\",\"officerId\":2}]}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/admin/complaints/CMP-1/priority")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"HIGH\",\"reason\":\"Urgent\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void officerEndpointsValidatePayloadsAndReturnExpectedDtos() throws Exception {
        when(officerDashboardService.getWorkloadSummary()).thenReturn(
                OfficerWorkloadSummaryDto.builder().officerId(2L).totalAssigned(5).activeAssignments(2).overdueAssignments(1).build()
        );
        mockMvc.perform(get("/api/officer/dashboard/workload")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.officerId").value(2))
                .andExpect(jsonPath("$.overdueAssignments").value(1));

        // Missing explicit visibility rejected
        mockMvc.perform(post("/api/officer/complaints/CMP-1/comments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Valve replaced\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(complaintService.addOfficerComment(eq("CMP-1"), any()))
                .thenReturn(ComplaintCommentResponseDto.builder().id(11L).message("Inspection done").visibleToCitizen(false).build());
        mockMvc.perform(post("/api/officer/complaints/CMP-1/comments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Inspection done\",\"visibility\":\"INTERNAL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visibleToCitizen").value(false));
    }

    @Test
    void adminFilteringBulkAssignEscalatePriorityAndPerformanceWork() throws Exception {
        when(complaintService.getComplaintsOfCurrentUserDepartment(
                any(), any(), any(), any(), any(), any(), any(), anyInt(), anyInt(), any(), any()))
                .thenReturn(new PageImpl<>(
                        List.of(DepartmentAdminComplaintResponse.builder().complaintId("CMP-1").priority("HIGH").build()),
                        PageRequest.of(0, 10),
                        1));
        mockMvc.perform(get("/api/admin/complaints/my-department?category=WATER&assigned=true&overdue=false")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].complaintId").value("CMP-1"));

        // Empty bulk-assign rejected
        mockMvc.perform(post("/api/admin/complaints/bulk-assign")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(complaintAssignmentService.bulkAssign(any())).thenReturn(
                BulkAssignResponseDto.builder().totalRequested(2).succeededCount(1).failedCount(1).results(List.of()).build()
        );
        mockMvc.perform(post("/api/admin/complaints/bulk-assign")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"complaintId\":\"CMP-1\",\"officerId\":2},{\"complaintId\":\"CMP-2\",\"officerId\":99}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.succeededCount").value(1))
                .andExpect(jsonPath("$.failedCount").value(1));

        when(complaintService.updateComplaintPriority(eq("CMP-1"), any()))
                .thenReturn(DepartmentAdminComplaintResponse.builder().complaintId("CMP-1").priority("HIGH").build());
        mockMvc.perform(patch("/api/admin/complaints/CMP-1/priority")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":\"HIGH\",\"reason\":\"Safety risk\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("HIGH"));

        when(complaintService.escalateComplaint(eq("CMP-1"), any()))
                .thenReturn(EscalationResponseDto.builder().id(9L).level("LEVEL_2").reason("Overdue 48h").build());
        mockMvc.perform(post("/api/admin/complaints/CMP-1/escalate")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"level\":\"LEVEL_2\",\"reason\":\"Overdue 48h\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("LEVEL_2"));

        when(departmentAdminDashboardService.getPerformanceReport(any(), any(), any()))
                .thenReturn(DepartmentPerformanceReportDto.builder().departmentId(10L).departmentName("Water").resolutionRatePercent(80.0).build());
        mockMvc.perform(get("/api/admin/dashboard/performance")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.departmentName").value("Water"))
                .andExpect(jsonPath("$.resolutionRatePercent").value(80.0));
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
