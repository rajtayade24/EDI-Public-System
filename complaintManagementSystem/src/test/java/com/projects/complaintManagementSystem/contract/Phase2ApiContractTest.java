package com.projects.complaintManagementSystem.contract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.citizen.CitizenDashboardController;
import com.projects.complaintManagementSystem.controller.officer.OfficerDashboardController;
import com.projects.complaintManagementSystem.controller.officer.OfficerComplaintController;
import com.projects.complaintManagementSystem.controller.user.AuthController;
import com.projects.complaintManagementSystem.controller.user.ComplaintController;
import com.projects.complaintManagementSystem.controller.user.ComplaintSearchController;
import com.projects.complaintManagementSystem.controller.user.OcrController;
import com.projects.complaintManagementSystem.controller.user.OtpController;
import com.projects.complaintManagementSystem.dto.request.ComplaintCreateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.OcrResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.ApiErrorResponse;
import com.projects.complaintManagementSystem.dto.response.common.ApiResponse;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintSearchResultDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.OfficerComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.listItem.ComplaintListItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.MonthlyCountDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerAssignedComplaintDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.entity.search.ComplaintSearchDocument;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.exceptions.ServiceUnavailableException;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.security.AuthUtil;
import com.projects.complaintManagementSystem.security.CustomUserDetailsService;
import com.projects.complaintManagementSystem.security.JwtAuthFilter;
import com.projects.complaintManagementSystem.security.OAuth2SuccesssHandler;
import com.projects.complaintManagementSystem.security.SecurityConfig;
import com.projects.complaintManagementSystem.service.CitizenDashboardService;
import com.projects.complaintManagementSystem.service.ComplaintService;
import com.projects.complaintManagementSystem.service.EmailOtpService;
import com.projects.complaintManagementSystem.service.OcrService;
import com.projects.complaintManagementSystem.service.OfficerDashboardService;
import com.projects.complaintManagementSystem.service.SmsOtpService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.service.search.ComplaintSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        AuthController.class,
        OtpController.class,
        OcrController.class,
        ComplaintController.class,
        OfficerComplaintController.class,
        ComplaintSearchController.class,
        CitizenDashboardController.class,
        OfficerDashboardController.class
})
@Import({
        SecurityConfig.class,
        JwtAuthFilter.class,
        AuthUtil.class,
        AppConfig.class,
        GlobalExceptionHandler.class,
        Phase2ApiContractTest.TestFaultConfig.class
})
@TestPropertySource(properties = {
        "jwt.secretkey=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF",
        "jwt.expirationMs=3600000",
        "app.cors.allowed-origins=http://localhost:5173"
})
class Phase2ApiContractTest {

    @TestConfiguration
    static class TestFaultConfig {
        @Bean
        FaultProbeController faultProbeController() {
            return new FaultProbeController();
        }
    }

    @RestController
    @RequestMapping("/api/test-faults")
    @PreAuthorize("isAuthenticated()")
    static class FaultProbeController {
        @GetMapping("/bad-request")
        public void badRequest() {
            throw new BadRequestException("Explicit validation check failed");
        }

        @GetMapping("/not-found")
        public void notFound() {
            throw new ResourceNotFoundException("Complaint record not found");
        }

        @GetMapping("/db-conflict")
        public void dbConflict() {
            throw new DataIntegrityViolationException("ERROR: duplicate key value violates unique constraint \"uk_users_email\"");
        }

        @GetMapping("/state-conflict")
        public void stateConflict() {
            throw new IllegalStateException("twilio.fromNumber not configured");
        }

        @GetMapping("/payload-too-large")
        public void payloadTooLarge() {
            throw new MaxUploadSizeExceededException(5_000_000L);
        }

        @GetMapping("/ai-unavailable")
        public void aiUnavailable() {
            throw new ServiceUnavailableException("Failed connecting to http://10.20.30.40:5000/internal-secret");
        }

        @GetMapping("/upstream-io")
        public void upstreamIo() {
            throw new ResourceAccessException("I/O error on POST request for \"http://10.20.30.40:5000/api\"");
        }

        @GetMapping("/upstream-502")
        public void upstream502() {
            throw HttpServerErrorException.create(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Internal Error",
                    HttpHeaders.EMPTY,
                    "secret_stack_trace_line_42".getBytes(StandardCharsets.UTF_8),
                    StandardCharsets.UTF_8
            );
        }

        @GetMapping("/unexpected")
        public void unexpected() {
            throw new RuntimeException("jdbc:postgresql://prod-db.internal:5432/complaints password=leaked");
        }
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private AuthUtil authUtil;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean private UserService userService;
    @MockitoBean private SmsOtpService smsOtpService;
    @MockitoBean private EmailOtpService emailOtpService;
    @MockitoBean private OcrService ocrService;
    @MockitoBean private ComplaintService complaintService;
    @MockitoBean private ComplaintSearchService complaintSearchService;
    @MockitoBean private CitizenDashboardService citizenDashboardService;
    @MockitoBean private OfficerDashboardService officerDashboardService;

    private User citizenUser;
    private User officerUser;
    private String citizenJwt;
    private String officerJwt;

    @BeforeEach
    void setUp() {
        citizenUser = User.builder()
                .id(11L)
                .firstName("Citizen")
                .lastName("Tester")
                .email("citizen@example.test")
                .mobile("9000000011")
                .password("encoded")
                .role(RoleType.CITIZEN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        officerUser = User.builder()
                .id(12L)
                .firstName("Officer")
                .lastName("Tester")
                .email("officer@example.test")
                .mobile("9000000012")
                .password("encoded")
                .role(RoleType.OFFICER)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        when(userRepository.findById(11L)).thenReturn(Optional.of(citizenUser));
        when(userRepository.findById(12L)).thenReturn(Optional.of(officerUser));

        citizenJwt = authUtil.generateToken(citizenUser);
        officerJwt = authUtil.generateToken(officerUser);
    }

    @Test
    void commonDtosSerializeCleanly() throws Exception {
        ApiResponse<Map<String, String>> response = ApiResponse.ok("Saved", Map.of("id", "CMP-1"));
        String apiJson = objectMapper.writeValueAsString(response);
        assertThat(apiJson).contains("\"success\":true", "\"message\":\"Saved\"", "\"id\":\"CMP-1\"");

        PagedResponse<String> paged = PagedResponse.from(
                new PageImpl<>(List.of("item-1", "item-2"), PageRequest.of(0, 10), 25)
        );
        String pagedJson = objectMapper.writeValueAsString(paged);
        assertThat(pagedJson).contains("\"totalElements\":25", "\"totalPages\":3", "\"first\":true", "\"last\":false");

        ComplaintSearchDocument doc = ComplaintSearchDocument.builder()
                .id("doc-1")
                .complaintDbId(99L)
                .complaintId("CMP-99")
                .title("Broken streetlight")
                .status("PENDING")
                .build();
        ComplaintSearchResultDto searchDto = ComplaintSearchResultDto.from(doc);
        assertThat(searchDto.getComplaintId()).isEqualTo("CMP-99");
        assertThat(searchDto.getTitle()).isEqualTo("Broken streetlight");

        ApiErrorResponse error = ApiErrorResponse.of(HttpStatus.BAD_REQUEST, "BAD_REQUEST", "Invalid", "/api/x");
        assertThat(error.getStatus()).isEqualTo(400);
        assertThat(error.getStatusCode()).isEqualTo("BAD_REQUEST");
    }

    @Test
    void requestDtoValidationAndSafeCharacterConstraintsReturn400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"<script>alert(1)</script>\",\"password\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("identifier")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("password")));

        mockMvc.perform(multipart("/api/complaints/analyze")
                        .param("complaint_text", "<script>xss</script>")
                        .param("latitude", "140.0")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        // Separated JSON metadata part + file part on complaint creation and status update
        when(complaintService.analyzeComplaint(any(ComplaintCreateRequest.class), any()))
                .thenReturn(CitizenComplaintResponse.builder().complaintId("CMP-77").status("PENDING").build());
        MockMultipartFile metadataPart = new MockMultipartFile(
                "metadata", "", MediaType.APPLICATION_JSON_VALUE,
                "{\"complaintText\":\"Broken street light near hospital\",\"latitude\":18.52,\"longitude\":73.85}".getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile evidencePart = new MockMultipartFile(
                "image", "photo.jpg", MediaType.IMAGE_JPEG_VALUE, "img-bytes".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/complaints/analyze")
                        .file(metadataPart)
                        .file(evidencePart)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complaintId").value("CMP-77"));

        when(complaintService.updateComplaintStatusForOfficer(eq("CMP-77"), any(ComplaintStatusUpdateRequest.class), any()))
                .thenReturn(OfficerComplaintResponse.builder().complaintId("CMP-77").status("RESOLVED").build());
        MockMultipartFile statusMetadata = new MockMultipartFile(
                "metadata", "", MediaType.APPLICATION_JSON_VALUE,
                "{\"status\":\"RESOLVED\",\"remarks\":\"Replaced fixture\"}".getBytes(StandardCharsets.UTF_8)
        );
        mockMvc.perform(multipart("/api/officer/complaints/CMP-77/status")
                        .file(statusMetadata)
                        .file(evidencePart)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    void typedOtpAndOcrAndDashboardAndHistoryAndSearchContractsWork() throws Exception {
        mockMvc.perform(post("/api/otp/mobile/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(smsOtpService.verifyOtp("9876543210", "123456")).thenReturn(true);
        when(smsOtpService.verifyOtp("9876543210", "000000")).thenReturn(false);

        mockMvc.perform(post("/api/otp/mobile/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9876543210\",\"otp\":\"123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Mobile verified successfully"));

        mockMvc.perform(post("/api/otp/mobile/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mobile\":\"9876543210\",\"otp\":\"000000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        when(ocrService.extractText(any())).thenReturn(
                OcrResponseDto.builder().textFound(true).textLength(5).extractedText("hello").build()
        );
        MockMultipartFile imageFile = new MockMultipartFile("file", "note.png", "image/png", "png".getBytes());
        mockMvc.perform(multipart("/api/ocr/extract-and-return")
                        .file(imageFile)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.textFound").value(true))
                .andExpect(jsonPath("$.extractedText").value("hello"));

        when(citizenDashboardService.getRecentComplaints()).thenReturn(List.of(
                ComplaintListItemDto.builder().complaintId("CMP-1").title("Road pothole").status("PENDING").build()
        ));
        when(citizenDashboardService.getTrend(6)).thenReturn(List.of(
                MonthlyCountDto.builder().month("2026-12").count(3L).build()
        ));
        when(officerDashboardService.getRecentAssignments()).thenReturn(List.of(
                OfficerAssignedComplaintDto.builder().complaintId("CMP-2").title("Water leak").build()
        ));

        mockMvc.perform(get("/api/citizen/dashboard/recent-complaints")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].complaintId").value("CMP-1"));

        mockMvc.perform(get("/api/citizen/dashboard/trend")
                        .param("months", "6")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].month").value("2026-12"));

        mockMvc.perform(get("/api/citizen/dashboard/trend")
                        .param("months", "99")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        mockMvc.perform(get("/api/officer/dashboard/recent-assignments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].complaintId").value("CMP-2"));

        when(complaintService.getComplaintHistory("CMP-100")).thenReturn(List.of(
                ComplaintStatusHistoryResponse.builder().id(1L).status("PENDING").remarks("Registered").build()
        ));
        mockMvc.perform(get("/api/complaints/CMP-100/history")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"))
                .andExpect(jsonPath("$[0].remarks").value("Registered"));

        when(complaintSearchService.search(eq("water"), eq(PageRequest.of(0, 100))))
                .thenReturn(new PageImpl<>(List.of(
                        ComplaintSearchResultDto.builder().complaintId("CMP-9").title("Water supply").build()
                ), PageRequest.of(0, 100), 1));
        mockMvc.perform(get("/api/search/complaints")
                        .param("q", "water")
                        .param("page", "-5")
                        .param("size", "500")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].complaintId").value("CMP-9"));
    }

    @Test
    void globalExceptionHandlerCoversAllStatusCodesWithoutLeakingRawDetails() throws Exception {
        mockMvc.perform(get("/api/test-faults/bad-request")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));

        mockMvc.perform(get("/api/test-faults/not-found")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));

        mockMvc.perform(get("/api/does-not-exist-route")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));

        mockMvc.perform(delete("/api/auth/login"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.error").value("METHOD_NOT_ALLOWED"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.error").value("UNSUPPORTED_MEDIA_TYPE"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("MALFORMED_REQUEST_BODY"))
                .andExpect(content().string(not(containsString("fasterxml"))));

        mockMvc.perform(get("/api/test-faults/db-conflict")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(content().string(not(containsString("uk_users_email"))));

        mockMvc.perform(get("/api/test-faults/state-conflict")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isConflict())
                .andExpect(content().string(not(containsString("twilio.fromNumber"))));

        mockMvc.perform(get("/api/test-faults/payload-too-large")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.error").value("PAYLOAD_TOO_LARGE"));

        mockMvc.perform(get("/api/test-faults/ai-unavailable")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error").value("SERVICE_UNAVAILABLE"))
                .andExpect(content().string(not(containsString("10.20.30.40"))));

        mockMvc.perform(get("/api/test-faults/upstream-io")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string(not(containsString("10.20.30.40"))));

        mockMvc.perform(get("/api/test-faults/upstream-502")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.error").value("UPSTREAM_SERVICE_ERROR"))
                .andExpect(content().string(not(containsString("secret_stack_trace"))));

        mockMvc.perform(get("/api/test-faults/unexpected")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenJwt))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred."))
                .andExpect(content().string(not(containsString("jdbc:"))));
    }
}
