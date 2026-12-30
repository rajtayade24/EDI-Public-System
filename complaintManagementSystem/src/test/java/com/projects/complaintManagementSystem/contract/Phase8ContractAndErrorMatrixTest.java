package com.projects.complaintManagementSystem.contract;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.admin.AdminComplaintController;
import com.projects.complaintManagementSystem.controller.admin.AdminDashboardController;
import com.projects.complaintManagementSystem.controller.citizen.CitizenComplaintController;
import com.projects.complaintManagementSystem.controller.officer.OfficerComplaintController;
import com.projects.complaintManagementSystem.controller.officer.OfficerDashboardController;
import com.projects.complaintManagementSystem.controller.superAdmin.AuditLogController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminDashboardController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminSlaPolicyController;
import com.projects.complaintManagementSystem.controller.user.ComplaintController;
import com.projects.complaintManagementSystem.controller.user.NotificationController;
import com.projects.complaintManagementSystem.dto.request.AiAnalyzeRequest;
import com.projects.complaintManagementSystem.dto.response.common.PageMetadataDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiAnalysisResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiRetrainJobResponse;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.exceptions.ServiceUnavailableException;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.security.AuthUtil;
import com.projects.complaintManagementSystem.security.CustomUserDetailsService;
import com.projects.complaintManagementSystem.security.JwtAuthFilter;
import com.projects.complaintManagementSystem.security.OAuth2SuccesssHandler;
import com.projects.complaintManagementSystem.security.SecurityConfig;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.ComplaintService;
import com.projects.complaintManagementSystem.service.DepartmentAdminDashboardService;
import com.projects.complaintManagementSystem.service.FeedbackService;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.OfficerDashboardService;
import com.projects.complaintManagementSystem.service.PythonAiService;
import com.projects.complaintManagementSystem.service.SlaPolicyService;
import com.projects.complaintManagementSystem.service.SuperAdminDashboardService;
import com.projects.complaintManagementSystem.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ComplaintController.class,
        CitizenComplaintController.class,
        NotificationController.class,
        OfficerComplaintController.class,
        OfficerDashboardController.class,
        AdminComplaintController.class,
        AdminDashboardController.class,
        SuperAdminDashboardController.class,
        SuperAdminSlaPolicyController.class,
        AuditLogController.class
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
class Phase8ContractAndErrorMatrixTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AuthUtil authUtil;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean private ComplaintService complaintService;
    @MockitoBean private ComplaintAssignmentService complaintAssignmentService;
    @MockitoBean private FeedbackService feedbackService;
    @MockitoBean private NotificationService notificationService;
    @MockitoBean private OfficerDashboardService officerDashboardService;
    @MockitoBean private DepartmentAdminDashboardService departmentAdminDashboardService;
    @MockitoBean private SuperAdminDashboardService superAdminDashboardService;
    @MockitoBean private SlaPolicyService slaPolicyService;
    @MockitoBean private AuditLogService auditLogService;
    @MockitoBean private UserService userService;

    private String citizenToken;
    private String officerToken;
    private String deptAdminToken;
    private String superAdminToken;

    @BeforeEach
    void setupUsers() {
        User citizen = buildUser(10L, "citizen@example.test", RoleType.CITIZEN);
        User officer = buildUser(20L, "officer@example.test", RoleType.OFFICER);
        User deptAdmin = buildUser(30L, "deptadmin@example.test", RoleType.DEPARTMENT_ADMIN);
        User superAdmin = buildUser(40L, "superadmin@example.test", RoleType.SUPER_ADMIN);

        stubAuth(citizen);
        stubAuth(officer);
        stubAuth(deptAdmin);
        stubAuth(superAdmin);

        citizenToken = "Bearer " + authUtil.generateToken(citizen);
        officerToken = "Bearer " + authUtil.generateToken(officer);
        deptAdminToken = "Bearer " + authUtil.generateToken(deptAdmin);
        superAdminToken = "Bearer " + authUtil.generateToken(superAdmin);

        when(userService.getCurrentUser()).thenReturn(citizen);
    }

    @Test
    void javaToFlaskAiMultipartAnalyzeAndRetrainContractsMatchSchema() throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);

        PythonAiService aiClient = new PythonAiService(restTemplate);
        ReflectionTestUtils.setField(aiClient, "pythonBaseUrl", "http://127.0.0.1:5000");
        ReflectionTestUtils.setField(aiClient, "internalToken", "demo-internal-token");

        String analyzeJson = """
                {
                  "request_id": "req-contract-01",
                  "complaint_text": "Streetlight out near Sector 4 clinic",
                  "analysis": {
                    "department": "ELECTRICITY",
                    "priority": "MEDIUM",
                    "sentiment": {"label": "NEGATIVE", "score": -0.42},
                    "keywords": ["streetlight"]
                  },
                  "risk_assessment": {
                    "risk_score": 14,
                    "risk_level": "SAFE",
                    "risk_flags": [],
                    "manual_review_recommended": false,
                    "advisory_only": true,
                    "rejection_permitted": false
                  },
                  "model_metadata": {
                    "department_model_version": "dept-tfidf-v1",
                    "priority_model_version": "prio-tfidf-v1",
                    "sentiment_model": "vader",
                    "calibration_implemented": false
                  },
                  "processing_metadata": {
                    "request_id": "req-contract-01",
                    "processed_at": "2026-04-01T10:15:30Z",
                    "duration_ms": 21,
                    "image_provided": true,
                    "image_validated": true
                  }
                }
                """;

        server.expect(once(), requestTo("http://127.0.0.1:5000/api/complaints/analyze"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Request-Id", "req-contract-01"))
                .andExpect(header("X-Internal-Token", "demo-internal-token"))
                .andRespond(withSuccess(analyzeJson, MediaType.APPLICATION_JSON));

        MockMultipartFile image = new MockMultipartFile(
                "image",
                "evidence.png",
                MediaType.IMAGE_PNG_VALUE,
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47}
        );
        AiAnalyzeRequest req = AiAnalyzeRequest.builder()
                .requestId("req-contract-01")
                .complaintText("Streetlight out near Sector 4 clinic")
                .latitude(18.5204)
                .longitude(73.8567)
                .locationHint("Sector 4 Gate")
                .build();

        AiAnalysisResponse response = aiClient.analyzeComplaint(req, image);
        assertThat(response.getRequestId()).isEqualTo("req-contract-01");
        assertThat(response.getAnalysis().getDepartment()).isEqualTo("ELECTRICITY");
        assertThat(response.getAnalysis().getPriority()).isEqualTo("MEDIUM");
        assertThat(response.getRiskAssessment().getAdvisoryOnly()).isTrue();
        assertThat(response.getRiskAssessment().getRejectionPermitted()).isFalse();
        assertThat(response.getProcessingMetadata().getImageProvided()).isTrue();

        server.reset();
        String retrainJson = """
                {
                  "job_id": "retrain-demo-001",
                  "status": "QUEUED",
                  "request_id": "req-retrain-01"
                }
                """;
        server.expect(once(), requestTo("http://127.0.0.1:5000/api/train"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Token", "demo-internal-token"))
                .andRespond(withStatus(HttpStatus.ACCEPTED).contentType(MediaType.APPLICATION_JSON).body(retrainJson));

        AiRetrainJobResponse job = aiClient.triggerRetrainJob();
        assertThat(job.getJobId()).isEqualTo("retrain-demo-001");
        assertThat(job.getStatus()).isEqualTo("QUEUED");

        server.reset();
        server.expect(once(), requestTo("http://127.0.0.1:5000/api/complaints/analyze"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new java.io.IOException("Connection refused")));

        assertThatThrownBy(() -> aiClient.analyzeComplaint(req, null))
                .isInstanceOf(ServiceUnavailableException.class);
        server.verify();
    }

    @Test
    void paginationEnvelopesAndValidationAndFileUploadErrorsFollowStandardContract() throws Exception {
        PagedResponse<CitizenComplaintResponse> paged = PagedResponse.<CitizenComplaintResponse>builder()
                .content(List.of(CitizenComplaintResponse.builder()
                        .complaintId("CMP-DEMO001")
                        .description("Streetlight near Ward 4 community hall is out")
                        .status(ComplaintStatusType.PENDING.name())
                        .priority(PriorityType.MEDIUM.name())
                        .build()))
                .page(PageMetadataDto.builder()
                        .number(0)
                        .size(10)
                        .totalElements(1)
                        .totalPages(1)
                        .first(true)
                        .last(true)
                        .empty(false)
                        .build())
                .build();

        when(complaintService.getMyComplaintsPaged(any(), any(), any(), any(), eq(0), eq(10), eq("createdAt"), eq("desc")))
                .thenReturn(paged);

        mockMvc.perform(get("/api/citizen/complaints")
                        .header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].complaintId").value("CMP-DEMO001"))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));

        when(notificationService.getNotificationsForUserPaged(eq(10L), any(), eq(0), eq(20), eq("createdAt"), eq("desc")))
                .thenReturn(PagedResponse.<NotificationResponseDto>builder()
                        .content(List.of())
                        .page(PageMetadataDto.builder().number(0).size(20).totalElements(0).totalPages(0).first(true).last(true).empty(true).build())
                        .build());

        mockMvc.perform(get("/api/notifications")
                        .header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page.size").value(20));

        // 400 validation failure on invalid enum parameter
        mockMvc.perform(get("/api/citizen/complaints")
                        .param("status", "INVALID_STATUS")
                        .header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors[0].code").value("TYPE_MISMATCH"));

        // 400 validation failure on complaint upload metadata (too short complaint_text)
        mockMvc.perform(multipart("/api/complaints/analyze")
                        .param("complaint_text", "hi")
                        .header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        // 400 invalid image format error on attachment upload
        MockMultipartFile exeFile = new MockMultipartFile(
                "file",
                "payload.exe",
                "application/octet-stream",
                "MZ".getBytes(StandardCharsets.UTF_8)
        );
        when(complaintService.addCitizenAttachment(eq("CMP-DEMO001"), any()))
                .thenThrow(new BadRequestException("Unsupported file type"));

        mockMvc.perform(multipart("/api/citizen/complaints/CMP-DEMO001/attachments")
                        .file(exeFile)
                        .header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message", containsString("Unsupported")));

        // 413 payload too large on upload
        MockMultipartFile bigFile = new MockMultipartFile(
                "file",
                "large.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                new byte[]{1, 2, 3}
        );
        when(complaintService.addCitizenAttachment(eq("CMP-DEMO002"), any()))
                .thenThrow(new MaxUploadSizeExceededException(5_242_880L));

        mockMvc.perform(multipart("/api/citizen/complaints/CMP-DEMO002/attachments")
                        .file(bigFile)
                        .header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.error").value("PAYLOAD_TOO_LARGE"));
    }

    @Test
    void roleAccessMatrixAndUnauthenticatedErrorsEnforcedAcrossAllFourRoles() throws Exception {
        // 401 Anonymous denied
        mockMvc.perform(get("/api/citizen/complaints"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHENTICATED"));

        // Citizen forbidden on Officer, Dept Admin, and Super Admin endpoints
        mockMvc.perform(get("/api/officer/dashboard/summary").header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCESS_DENIED"));
        mockMvc.perform(get("/api/admin/dashboard/summary").header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/super-admin/dashboard/summary").header(HttpHeaders.AUTHORIZATION, citizenToken))
                .andExpect(status().isForbidden());

        // Officer forbidden on Citizen, Dept Admin, Super Admin endpoints
        mockMvc.perform(get("/api/citizen/complaints").header(HttpHeaders.AUTHORIZATION, officerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/dashboard/summary").header(HttpHeaders.AUTHORIZATION, officerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/super-admin/sla-policies").header(HttpHeaders.AUTHORIZATION, officerToken))
                .andExpect(status().isForbidden());

        // Department Admin forbidden on Super Admin global logs & Super Admin dashboard
        mockMvc.perform(get("/api/super-admin/logs").header(HttpHeaders.AUTHORIZATION, deptAdminToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/super-admin/dashboard/summary").header(HttpHeaders.AUTHORIZATION, deptAdminToken))
                .andExpect(status().isForbidden());

        // Super Admin forbidden on Citizen-only complaint filing endpoint
        mockMvc.perform(multipart("/api/complaints/analyze")
                        .param("complaint_text", "Super admin cannot submit citizen complaint")
                        .header(HttpHeaders.AUTHORIZATION, superAdminToken))
                .andExpect(status().isForbidden());
    }

    private User buildUser(Long id, String email, RoleType role) {
        return User.builder()
                .id(id)
                .email(email)
                .firstName("Demo")
                .lastName(role.name())
                .mobile("90000000" + id)
                .password("enc")
                .role(role)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
    }

    private void stubAuth(User user) {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(customUserDetailsService.loadUserByUsername(user.getEmail())).thenReturn(user);
    }
}
