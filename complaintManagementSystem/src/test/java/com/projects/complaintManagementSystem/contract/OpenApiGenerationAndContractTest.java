package com.projects.complaintManagementSystem.contract;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.config.OpenApiConfig;
import com.projects.complaintManagementSystem.controller.admin.AdminComplaintController;
import com.projects.complaintManagementSystem.controller.admin.AdminComplaintSearchAdminController;
import com.projects.complaintManagementSystem.controller.admin.AdminDashboardController;
import com.projects.complaintManagementSystem.controller.admin.AdminOfficersController;
import com.projects.complaintManagementSystem.controller.citizen.CitizenComplaintController;
import com.projects.complaintManagementSystem.controller.citizen.CitizenDashboardController;
import com.projects.complaintManagementSystem.controller.citizen.CitizenProfileController;
import com.projects.complaintManagementSystem.controller.officer.OfficerComplaintController;
import com.projects.complaintManagementSystem.controller.officer.OfficerDashboardController;
import com.projects.complaintManagementSystem.controller.superAdmin.AuditLogController;
import com.projects.complaintManagementSystem.controller.superAdmin.PdfReportController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminAiController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminComplaintAssignmentController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminComplaintController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminComplaintSearchController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminComplaintStatusHistoryController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminDashboardController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminDepartmentController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminEscalationController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminOfficerController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminSlaPolicyController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminSystemController;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminUserController;
import com.projects.complaintManagementSystem.controller.user.AuthController;
import com.projects.complaintManagementSystem.controller.user.ComplaintController;
import com.projects.complaintManagementSystem.controller.user.ComplaintSearchController;
import com.projects.complaintManagementSystem.controller.user.ComplaintVisionController;
import com.projects.complaintManagementSystem.controller.user.FcmController;
import com.projects.complaintManagementSystem.controller.user.FeedbackController;
import com.projects.complaintManagementSystem.controller.user.GoogleMapsController;
import com.projects.complaintManagementSystem.controller.user.NotificationController;
import com.projects.complaintManagementSystem.controller.user.OcrController;
import com.projects.complaintManagementSystem.controller.user.OtpController;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.security.AuthUtil;
import com.projects.complaintManagementSystem.security.CustomUserDetailsService;
import com.projects.complaintManagementSystem.security.JwtAuthFilter;
import com.projects.complaintManagementSystem.security.OAuth2SuccesssHandler;
import com.projects.complaintManagementSystem.security.SecurityConfig;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.CitizenDashboardService;
import com.projects.complaintManagementSystem.service.ComplaintAssignmentService;
import com.projects.complaintManagementSystem.service.ComplaintService;
import com.projects.complaintManagementSystem.service.ComplaintStatusHistoryService;
import com.projects.complaintManagementSystem.service.ComplaintVisionService;
import com.projects.complaintManagementSystem.service.DepartmentAdminDashboardService;
import com.projects.complaintManagementSystem.service.DepartmentService;
import com.projects.complaintManagementSystem.service.EmailOtpService;
import com.projects.complaintManagementSystem.service.EscalationMonitorService;
import com.projects.complaintManagementSystem.service.FcmService;
import com.projects.complaintManagementSystem.service.FeedbackService;
import com.projects.complaintManagementSystem.service.GoogleMapsService;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.OcrService;
import com.projects.complaintManagementSystem.service.OfficerDashboardService;
import com.projects.complaintManagementSystem.service.PdfReportService;
import com.projects.complaintManagementSystem.service.PythonAiService;
import com.projects.complaintManagementSystem.service.SlaPolicyService;
import com.projects.complaintManagementSystem.service.SmsOtpService;
import com.projects.complaintManagementSystem.service.SuperAdminDashboardService;
import com.projects.complaintManagementSystem.service.SystemHealthService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchService;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchSyncService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        OtpController.class,
        ComplaintController.class,
        ComplaintSearchController.class,
        ComplaintVisionController.class,
        OcrController.class,
        GoogleMapsController.class,
        FeedbackController.class,
        NotificationController.class,
        FcmController.class,
        CitizenComplaintController.class,
        CitizenDashboardController.class,
        CitizenProfileController.class,
        OfficerComplaintController.class,
        OfficerDashboardController.class,
        AdminComplaintController.class,
        AdminDashboardController.class,
        AdminOfficersController.class,
        AdminComplaintSearchAdminController.class,
        SuperAdminAiController.class,
        SuperAdminComplaintController.class,
        SuperAdminComplaintAssignmentController.class,
        SuperAdminComplaintSearchController.class,
        SuperAdminComplaintStatusHistoryController.class,
        SuperAdminDashboardController.class,
        SuperAdminDepartmentController.class,
        SuperAdminEscalationController.class,
        SuperAdminOfficerController.class,
        SuperAdminSlaPolicyController.class,
        SuperAdminSystemController.class,
        SuperAdminUserController.class,
        AuditLogController.class,
        PdfReportController.class
})
@Import({
        OpenApiConfig.class,
        SecurityConfig.class,
        JwtAuthFilter.class,
        AuthUtil.class,
        AppConfig.class,
        GlobalExceptionHandler.class
})
@ImportAutoConfiguration(classes = {
        org.springdoc.core.configuration.SpringDocConfiguration.class,
        org.springdoc.core.properties.SpringDocConfigProperties.class,
        org.springdoc.core.configuration.SpringDocSecurityConfiguration.class,
        org.springdoc.core.configuration.SpringDocPageableConfiguration.class,
        org.springdoc.core.configuration.SpringDocSortConfiguration.class,
        org.springdoc.core.configuration.SpringDocSpecPropertiesConfiguration.class,
        org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration.class,
        org.springdoc.webmvc.core.configuration.MultipleOpenApiSupportConfiguration.class
})
@ActiveProfiles("prod")
@TestPropertySource(properties = {
        "jwt.secretkey=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF",
        "jwt.expirationMs=3600000",
        "app.cors.allowed-origins=http://localhost:5173"
})
class OpenApiGenerationAndContractTest {

    private static final List<String> EXPECTED_GROUPS = List.of(
            "authentication",
            "citizen",
            "officer",
            "department-admin",
            "super-admin",
            "notifications",
            "reports",
            "integrations"
    );

    private static final List<Pattern> FORBIDDEN_SECRET_PATTERNS = List.of(
            Pattern.compile("-----BEGIN [A-Z ]*PRIVATE KEY-----"),
            Pattern.compile("AIza[0-9A-Za-z_-]{20,}"),
            Pattern.compile("0123456789ABCDEF0123456789ABCDEF")
    );

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuthUtil authUtil;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean private AuditLogService auditLogService;
    @MockitoBean private CitizenDashboardService citizenDashboardService;
    @MockitoBean private ComplaintAssignmentService complaintAssignmentService;
    @MockitoBean private ComplaintSearchService complaintSearchService;
    @MockitoBean private ComplaintSearchSyncService complaintSearchSyncService;
    @MockitoBean private ComplaintService complaintService;
    @MockitoBean private ComplaintStatusHistoryService complaintStatusHistoryService;
    @MockitoBean private ComplaintVisionService complaintVisionService;
    @MockitoBean private DepartmentAdminDashboardService departmentAdminDashboardService;
    @MockitoBean private DepartmentService departmentService;
    @MockitoBean private EmailOtpService emailOtpService;
    @MockitoBean private EscalationMonitorService escalationMonitorService;
    @MockitoBean private FcmService fcmService;
    @MockitoBean private FeedbackService feedbackService;
    @MockitoBean private GoogleMapsService googleMapsService;
    @MockitoBean private NotificationService notificationService;
    @MockitoBean private OcrService ocrService;
    @MockitoBean private OfficerDashboardService officerDashboardService;
    @MockitoBean private PdfReportService pdfReportService;
    @MockitoBean private PythonAiService pythonAiService;
    @MockitoBean private SlaPolicyService slaPolicyService;
    @MockitoBean private SmsOtpService mobileOtpService;
    @MockitoBean private SuperAdminDashboardService superAdminDashboardService;
    @MockitoBean private SystemHealthService systemHealthService;
    @MockitoBean private UserService userService;

    private String adminBearerToken;

    @BeforeEach
    void setUpAuth() {
        User superAdmin = User.builder()
                .id(1L)
                .email("superadmin@example.test")
                .firstName("System")
                .lastName("Admin")
                .mobile("9000000001")
                .password("enc")
                .role(RoleType.SUPER_ADMIN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(customUserDetailsService.loadUserByUsername("superadmin@example.test")).thenReturn(superAdmin);
        adminBearerToken = "Bearer " + authUtil.generateToken(superAdmin);
    }

    @Test
    void generatesOpenApiJsonAndVerifiesAllControllerMappingsAndGroupsWithoutSecrets() throws Exception {
        String rawOpenApiJson = mockMvc.perform(get("/v3/api-docs")
                        .header(HttpHeaders.AUTHORIZATION, adminBearerToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        JsonNode root = objectMapper.readTree(rawOpenApiJson);
        assertThat(root.path("openapi").asText()).startsWith("3.");
        assertThat(root.path("info").path("title").asText()).contains("Civic Complaint Management System API");
        assertThat(root.path("components").path("securitySchemes").has("bearerAuth")).isTrue();
        assertThat(root.path("components").path("schemas").has("ApiErrorResponse")).isTrue();

        JsonNode documentedPaths = root.path("paths");
        Set<String> documentedPathKeys = new TreeSet<>();
        documentedPaths.fieldNames().forEachRemaining(documentedPathKeys::add);

        Set<String> activeControllerApiPaths = new TreeSet<>();
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            Set<String> patterns = info.getPatternValues();
            for (String pattern : patterns) {
                if (pattern.startsWith("/api/")) {
                    activeControllerApiPaths.add(pattern);
                }
            }
        });

        assertThat(activeControllerApiPaths)
                .as("Active production controller /api/** paths should be registered")
                .isNotEmpty();

        assertThat(documentedPathKeys)
                .as("Every active /api/** controller path must appear in generated OpenAPI /v3/api-docs")
                .containsAll(activeControllerApiPaths);

        for (String group : EXPECTED_GROUPS) {
            String groupJson = mockMvc.perform(get("/v3/api-docs/" + group)
                            .header(HttpHeaders.AUTHORIZATION, adminBearerToken))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsString(StandardCharsets.UTF_8);

            JsonNode groupNode = objectMapper.readTree(groupJson);
            assertThat(groupNode.path("paths").size())
                    .as("OpenAPI group '%s' must contain endpoints", group)
                    .isGreaterThan(0);

            // Check that global error responses are attached cleanly in grouped specs
            JsonNode firstPath = groupNode.path("paths").elements().next();
            JsonNode firstOp = firstPath.elements().next();
            assertThat(firstOp.path("responses").has("400")).isTrue();
            assertThat(firstOp.path("responses").has("401")).isTrue();
            assertThat(firstOp.path("responses").has("403")).isTrue();
        }

        // Write formatted OpenAPI specification locally under docs/backend-ai/openapi-spring-boot.json
        Path docsDir = Files.exists(Path.of("docs/backend-ai"))
                ? Path.of("docs/backend-ai")
                : Path.of("../docs/backend-ai");
        Files.createDirectories(docsDir);
        Path outputSpec = docsDir.resolve("openapi-spring-boot.json");

        ObjectMapper prettyMapper = objectMapper.copy().enable(SerializationFeature.INDENT_OUTPUT);
        String formattedSpec = prettyMapper.writeValueAsString(root);
        Files.writeString(outputSpec, formattedSpec, StandardCharsets.UTF_8);

        assertThat(Files.exists(outputSpec)).isTrue();
        for (Pattern forbidden : FORBIDDEN_SECRET_PATTERNS) {
            assertThat(forbidden.matcher(formattedSpec).find())
                    .as("Generated OpenAPI spec must not match secret pattern %s", forbidden.pattern())
                    .isFalse();
        }

        Path aiOpenApi = docsDir.resolve("AI_SERVICE_OPENAPI.yaml");
        assertThat(Files.exists(aiOpenApi)).isTrue();
        String aiYaml = Files.readString(aiOpenApi, StandardCharsets.UTF_8);
        assertThat(aiYaml).contains("/api/complaints/analyze", "/health", "/ready", "/api/train");
        for (Pattern forbidden : FORBIDDEN_SECRET_PATTERNS) {
            assertThat(forbidden.matcher(aiYaml).find())
                    .as("AI OpenAPI spec must not match secret pattern %s", forbidden.pattern())
                    .isFalse();
        }
    }
}
