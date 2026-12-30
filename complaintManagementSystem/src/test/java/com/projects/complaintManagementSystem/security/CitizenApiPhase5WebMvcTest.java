package com.projects.complaintManagementSystem.security;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.controller.citizen.CitizenComplaintController;
import com.projects.complaintManagementSystem.controller.citizen.CitizenProfileController;
import com.projects.complaintManagementSystem.controller.user.AuthController;
import com.projects.complaintManagementSystem.controller.user.NotificationController;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PageMetadataDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenTimelineEventDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.MarkAllReadResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.CitizenProfileResponseDto;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.GlobalExceptionHandler;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.ComplaintService;
import com.projects.complaintManagementSystem.service.FeedbackService;
import com.projects.complaintManagementSystem.service.NotificationService;
import com.projects.complaintManagementSystem.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        CitizenComplaintController.class,
        CitizenProfileController.class,
        AuthController.class,
        NotificationController.class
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
class CitizenApiPhase5WebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthUtil authUtil;

    @MockitoBean private UserRepository userRepository;
    @MockitoBean private CustomUserDetailsService customUserDetailsService;
    @MockitoBean private OAuth2SuccesssHandler oAuth2SuccesssHandler;
    @MockitoBean private ClientRegistrationRepository clientRegistrationRepository;
    @MockitoBean private ComplaintService complaintService;
    @MockitoBean private FeedbackService feedbackService;
    @MockitoBean private UserService userService;
    @MockitoBean private NotificationService notificationService;

    private User citizenUser;
    private User officerUser;
    private String citizenToken;
    private String officerToken;

    @BeforeEach
    void setUp() {
        citizenUser = User.builder()
                .id(1L)
                .firstName("Asha")
                .lastName("Patil")
                .email("asha@example.test")
                .mobile("9876543210")
                .password("encoded")
                .role(RoleType.CITIZEN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        officerUser = User.builder()
                .id(2L)
                .firstName("Ravi")
                .lastName("Officer")
                .email("ravi@example.test")
                .mobile("9876543211")
                .password("encoded")
                .role(RoleType.OFFICER)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(citizenUser));
        when(userRepository.findById(2L)).thenReturn(Optional.of(officerUser));
        when(userService.getCurrentUser()).thenReturn(citizenUser);

        citizenToken = authUtil.generateToken(citizenUser);
        officerToken = authUtil.generateToken(officerUser);
    }

    @Test
    void unauthenticatedRequestsReturn401AndNonCitizenReturns403() throws Exception {
        mockMvc.perform(get("/api/citizen/complaints")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/citizen/profile")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/auth/me")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"firstName\":\"A\",\"lastName\":\"B\",\"mobile\":\"9876543210\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/notifications")).andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/citizen/complaints")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/citizen/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/citizen/complaints/CMP-1/comments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + officerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"hello\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void citizenProfileValidatesAllowlistAndRejectsMassAssignmentFields() throws Exception {
        when(userService.getCitizenProfile()).thenReturn(CitizenProfileResponseDto.builder()
                .id(1L).email("asha@example.test").firstName("Asha").lastName("Patil")
                .mobile("9876543210").role(RoleType.CITIZEN).build());

        mockMvc.perform(get("/api/citizen/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.test"));

        // Unknown / privileged field must be rejected
        mockMvc.perform(patch("/api/citizen/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Asha\",\"lastName\":\"Patil\",\"mobile\":\"9876543210\",\"role\":\"SUPER_ADMIN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        // Invalid mobile validation error
        mockMvc.perform(patch("/api/citizen/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"lastName\":\"Patil\",\"mobile\":\"abc\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(userService.updateCitizenProfile(any())).thenReturn(CitizenProfileResponseDto.builder()
                .id(1L).firstName("Asha").lastName("Patil").mobile("9876543210").role(RoleType.CITIZEN).build());

        mockMvc.perform(patch("/api/citizen/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Asha\",\"lastName\":\"Patil\",\"mobile\":\"9876543210\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Asha"));
    }

    @Test
    void citizenComplaintsCommentsAttachmentsFeedbackAndNotificationsWorkCleanly() throws Exception {
        when(complaintService.getMyComplaintsPaged(any(), any(), any(), any(), anyInt(), anyInt(), any(), any()))
                .thenReturn(PagedResponse.<CitizenComplaintResponse>builder()
                        .content(List.of(CitizenComplaintResponse.builder().complaintId("CMP-1").title("Road").build()))
                        .page(PageMetadataDto.builder().number(0).size(10).totalElements(1).totalPages(1).first(true).last(true).empty(false).build())
                        .build());

        mockMvc.perform(get("/api/citizen/complaints?page=0&size=10&status=PENDING")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].complaintId").value("CMP-1"))
                .andExpect(jsonPath("$.page.totalElements").value(1));

        when(complaintService.getCitizenTimeline("CMP-1")).thenReturn(List.of(
                CitizenTimelineEventDto.builder().eventType("STATUS_CHANGE").status("PENDING").actorRole("CITIZEN").timestamp(LocalDateTime.now()).build()
        ));
        mockMvc.perform(get("/api/citizen/complaints/CMP-1/timeline")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventType").value("STATUS_CHANGE"));

        // Safe text validation failure on comment
        mockMvc.perform(post("/api/citizen/complaints/CMP-1/comments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"<script>alert(1)</script>\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(complaintService.addCitizenComment(eq("CMP-1"), any()))
                .thenReturn(ComplaintCommentResponseDto.builder().id(10L).message("Follow up").visibleToCitizen(true).build());
        mockMvc.perform(post("/api/citizen/complaints/CMP-1/comments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Follow up\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visibleToCitizen").value(true));

        MockMultipartFile evidence = new MockMultipartFile("file", "photo.png", "image/png", "data".getBytes());
        when(complaintService.addCitizenAttachment(eq("CMP-1"), any()))
                .thenReturn(ComplaintFileResponseDto.builder().url("https://cdn/photo.png").publicId("p1").resourceType("image").build());
        mockMvc.perform(multipart("/api/citizen/complaints/CMP-1/attachments")
                        .file(evidence)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value("https://cdn/photo.png"));

        // Invalid feedback rating (>5) rejected
        mockMvc.perform(post("/api/citizen/complaints/CMP-1/feedback")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

        when(feedbackService.submitCitizenFeedback(eq("CMP-1"), any()))
                .thenReturn(FeedbackResponseDto.builder().id(4L).complaintId("CMP-1").rating(5).comment("Good").build());
        mockMvc.perform(post("/api/citizen/complaints/CMP-1/feedback")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"comment\":\"Good\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(5));

        when(notificationService.getNotificationsForUserPaged(eq(1L), any(), anyInt(), anyInt(), any(), any()))
                .thenReturn(PagedResponse.<NotificationResponseDto>builder()
                        .content(List.of(NotificationResponseDto.builder().id(8L).title("Update").readStatus(false).build()))
                        .page(PageMetadataDto.builder().number(0).size(20).totalElements(1).totalPages(1).first(true).last(true).empty(false).build())
                        .build());
        mockMvc.perform(get("/api/notifications?unreadOnly=true")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Update"));

        when(notificationService.markAllAsRead(1L))
                .thenReturn(MarkAllReadResponseDto.builder().updatedCount(2).unreadCount(0L).build());
        mockMvc.perform(put("/api/notifications/read-all")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedCount").value(2));
        mockMvc.perform(patch("/api/notifications/read-all")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + citizenToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0));
    }
}
