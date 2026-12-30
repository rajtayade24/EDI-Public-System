package com.projects.complaintManagementSystem.contract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.superAdmin.SuperAdminAiController;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiAnalysisResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiRetrainJobResponse;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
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
import com.projects.complaintManagementSystem.service.PythonAiService;
import com.projects.complaintManagementSystem.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SuperAdminAiController.class)
@Import({
        SecurityConfig.class,
        JwtAuthFilter.class,
        AuthUtil.class,
        AppConfig.class,
        GlobalExceptionHandler.class
})
@TestPropertySource(properties = {
        "jwt.secretkey=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF",
        "jwt.expirationMs=3600000",
        "app.cors.allowed-origins=http://localhost:5173"
})
class AiContractMappingTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuthUtil authUtil;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean private PythonAiService pythonAiServiceMock;
    @MockitoBean private AuditLogService auditLogService;
    @MockitoBean private UserService userService;

    @Test
    void flaskSnakeCasePayloadDeserializesIntoJavaCamelCaseDto() throws Exception {
        String flaskJson = """
                {
                  "request_id": "req-sync-001",
                  "complaint_text": "Main water pipe burst near hospital",
                  "analysis": {
                    "department": "Water",
                    "priority": "high",
                    "sentiment": {"label": "negative", "score": -0.92},
                    "keywords": ["burst", "water"]
                  },
                  "risk_assessment": {
                    "risk_score": 75,
                    "risk_level": "HIGH_RISK",
                    "risk_flags": ["context_mismatch"],
                    "manual_review_recommended": true,
                    "advisory_only": true,
                    "rejection_permitted": false
                  },
                  "risk_score": 75,
                  "risk_level": "HIGH_RISK",
                  "risk_flags": ["context_mismatch"],
                  "fraud_score": 75,
                  "fraud_level": "HIGH_RISK",
                  "fraud_flags": ["context_mismatch"],
                  "manual_review_recommended": true,
                  "advisory_only": true,
                  "model_metadata": {
                    "department_model_version": "linearsvc-tfidf-v1",
                    "priority_model_version": "rf-tfidf-v1",
                    "sentiment_model": "cardiffnlp/twitter-roberta-base-sentiment",
                    "calibration_implemented": false,
                    "calibrated_probabilities": null
                  },
                  "processing_metadata": {
                    "request_id": "req-sync-001",
                    "processed_at": "2026-12-11T14:30:00+00:00",
                    "duration_ms": 14,
                    "image_provided": false,
                    "image_validated": false
                  },
                  "location": {
                    "latitude": 18.5204,
                    "longitude": 73.8567,
                    "location_hint": "Pune"
                  }
                }
                """;

        AiAnalysisResponse dto = objectMapper.readValue(flaskJson, AiAnalysisResponse.class);

        assertThat(dto.getRequestId()).isEqualTo("req-sync-001");
        assertThat(dto.getComplaintId()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getAnalysis().getDepartment()).isEqualTo("Water");
        assertThat(dto.getAnalysis().getPriority()).isEqualTo("high");
        assertThat(dto.getAnalysis().getSentiment().getLabel()).isEqualTo("negative");
        assertThat(dto.getAnalysis().getKeywords()).containsExactly("burst", "water");
        assertThat(dto.resolveRiskScore()).isEqualTo(75);
        assertThat(dto.resolveRiskLevel()).isEqualTo("HIGH_RISK");
        assertThat(dto.isManualReviewFlagged()).isTrue();
        assertThat(dto.getAdvisoryOnly()).isTrue();
        assertThat(dto.getRiskAssessment().getRejectionPermitted()).isFalse();
        assertThat(dto.getModelMetadata().getDepartmentModelVersion()).isEqualTo("linearsvc-tfidf-v1");
        assertThat(dto.getModelMetadata().getCalibrationImplemented()).isFalse();
        assertThat(dto.resolveCalibratedConfidence()).isNull();
        assertThat(dto.getProcessingMetadata().getRequestId()).isEqualTo("req-sync-001");
        assertThat(dto.getLocation().getLocationHint()).isEqualTo("Pune");
    }

    @Test
    void pythonAiServiceSendsInternalTokenAndRequestIdAndMapsErrors() throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();

        PythonAiService client = new PythonAiService(restTemplate);
        ReflectionTestUtils.setField(client, "pythonBaseUrl", "http://ai.local:5000");
        ReflectionTestUtils.setField(client, "internalToken", "shared-secret");

        String okJson = """
                {
                  "request_id": "req-abc",
                  "complaint_text": "Streetlight out",
                  "analysis": {"department": "Electricity", "priority": "medium", "sentiment": {"label": "neutral", "score": 0.0}, "keywords": []},
                  "risk_score": 0,
                  "risk_level": "SAFE",
                  "manual_review_recommended": false,
                  "advisory_only": true
                }
                """;

        server.expect(once(), requestTo("http://ai.local:5000/api/complaints/analyze"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Internal-Token", "shared-secret"))
                .andExpect(header("X-Request-Id", containsString("-")))
                .andRespond(withSuccess(okJson, MediaType.APPLICATION_JSON));

        AiAnalysisResponse ok = client.analyzeComplaint("Streetlight out", null, 18.5, 73.8, "Ward 1");
        assertThat(ok.getAnalysis().getDepartment()).isEqualTo("Electricity");
        assertThat(ok.isManualReviewFlagged()).isFalse();
        server.verify();

        // 400 -> BadRequestException
        server.reset();
        server.expect(once(), requestTo("http://ai.local:5000/api/complaints/analyze"))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST).body("{\"error\":\"invalid\"}"));
        assertThatThrownBy(() -> client.analyzeComplaint("Bad input", null, null, null, null))
                .isInstanceOf(BadRequestException.class);

        // 503 -> ServiceUnavailableException
        server.reset();
        server.expect(once(), requestTo("http://ai.local:5000/api/complaints/analyze"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).body("{\"error\":\"models down\"}"));
        assertThatThrownBy(() -> client.analyzeComplaint("Valid text", null, null, null, null))
                .isInstanceOf(ServiceUnavailableException.class);
    }

    @Test
    void superAdminOnlyAiRetrainEndpointsEnforceRoleAndReturnTypedJob() throws Exception {
        User citizen = buildUser(1L, RoleType.CITIZEN);
        User deptAdmin = buildUser(2L, RoleType.DEPARTMENT_ADMIN);
        User superAdmin = buildUser(3L, RoleType.SUPER_ADMIN);

        when(userRepository.findById(1L)).thenReturn(Optional.of(citizen));
        when(userRepository.findById(2L)).thenReturn(Optional.of(deptAdmin));
        when(userRepository.findById(3L)).thenReturn(Optional.of(superAdmin));

        mockMvc.perform(post("/api/super-admin/ai/retrain")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + authUtil.generateToken(citizen)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/super-admin/ai/retrain")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + authUtil.generateToken(deptAdmin)))
                .andExpect(status().isForbidden());

        AiRetrainJobResponse job = AiRetrainJobResponse.builder()
                .jobId("TRN-123456")
                .status("QUEUED")
                .requestId("req-sa-1")
                .build();
        when(userService.getCurrentUser()).thenReturn(superAdmin);
        when(pythonAiServiceMock.triggerRetrainJob()).thenReturn(job);
        when(pythonAiServiceMock.getRetrainJobStatus("TRN-123456")).thenReturn(
                AiRetrainJobResponse.builder().jobId("TRN-123456").status("COMPLETED").build()
        );

        String superJwt = authUtil.generateToken(superAdmin);
        mockMvc.perform(post("/api/super-admin/ai/retrain")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superJwt))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.job_id").value("TRN-123456"))
                .andExpect(jsonPath("$.status").value("QUEUED"));

        mockMvc.perform(get("/api/super-admin/ai/retrain/TRN-123456")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + superJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(pythonAiServiceMock).triggerRetrainJob();
        verify(pythonAiServiceMock).getRetrainJobStatus("TRN-123456");
    }

    private User buildUser(Long id, RoleType role) {
        return User.builder()
                .id(id)
                .firstName("Test")
                .lastName(role.name())
                .email("u" + id + "@example.test")
                .mobile("900000000" + id)
                .password("encoded")
                .role(role)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
    }
}
