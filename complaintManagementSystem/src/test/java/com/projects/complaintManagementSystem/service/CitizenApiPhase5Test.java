package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.dto.request.CitizenAddressUpdateDto;
import com.projects.complaintManagementSystem.dto.request.CitizenCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.request.CitizenFeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.request.CitizenProfileUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.CloudUploadResult;
import com.projects.complaintManagementSystem.dto.response.FeedbackResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.ComplaintFileResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.CitizenTimelineEventDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.MarkAllReadResponseDto;
import com.projects.complaintManagementSystem.dto.response.notification.NotificationResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.CitizenProfileResponseDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintComment;
import com.projects.complaintManagementSystem.entity.ComplaintFile;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.entity.Notification;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.NotificationType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.mapper.ComplaintDomainMapper;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.messaging.RabbitEventPublisher;
import com.projects.complaintManagementSystem.repository.AIAnalysisRepository;
import com.projects.complaintManagementSystem.repository.AddressRepository;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintCommentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import com.projects.complaintManagementSystem.repository.NotificationRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.security.AuthUtil;
import com.projects.complaintManagementSystem.service.impl.ComplaintServiceImpl;
import com.projects.complaintManagementSystem.service.impl.FeedbackServiceImpl;
import com.projects.complaintManagementSystem.service.impl.NotificationServiceImpl;
import com.projects.complaintManagementSystem.service.impl.UserServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CitizenApiPhase5Test {

    @Mock private ComplaintRepository complaintRepository;
    @Mock private AIAnalysisRepository aiAnalysisRepository;
    @Mock private ComplaintAssignmentRepository complaintAssignmentRepository;
    @Mock private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock private ComplaintCommentRepository complaintCommentRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private PythonAiService pythonAiService;
    @Mock private UserService userService;
    @Mock private UserRepository userRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private CloudService cloudService;
    @Mock private RabbitEventPublisher rabbitEventPublisher;
    @Mock private AuditLogService auditLogService;
    @Mock private ComplaintLifecycleService complaintLifecycleService;
    @Mock private FeedbackRepository feedbackRepository;
    @Mock private NotificationService notificationService;
    @Mock private NotificationRepository notificationRepository;
    @Mock private SimpMessagingTemplate messagingTemplate;
    @Mock private AuthUtil authUtil;
    @Mock private AppConfig appConfig;

    @Spy private ModelMapper modelMapper = new ModelMapper();
    @Spy private ComplaintSubResourceMapper subResourceMapper = new ComplaintSubResourceMapper();
    @Spy private ComplaintDomainMapper domainMapper = new ComplaintDomainMapper(subResourceMapper);

    @InjectMocks private ComplaintServiceImpl complaintService;
    @InjectMocks private FeedbackServiceImpl feedbackService;

    private UserServiceImpl userServiceImpl;
    private NotificationServiceImpl notificationServiceImpl;

    private User citizenA;
    private User citizenB;
    private User officer;
    private Department roadsDept;
    private Complaint activeComplaint;
    private Complaint resolvedComplaint;

    @BeforeEach
    void setUp() {
        userServiceImpl = new UserServiceImpl(
                userRepository,
                modelMapper,
                authUtil,
                appConfig,
                addressRepository,
                departmentRepository,
                complaintAssignmentRepository,
                auditLogService
        );
        notificationServiceImpl = new NotificationServiceImpl(
                complaintRepository,
                notificationRepository,
                messagingTemplate,
                new com.fasterxml.jackson.databind.ObjectMapper()
        );

        roadsDept = Department.builder().id(1L).name("Roads").build();
        citizenA = User.builder()
                .id(11L)
                .firstName("Asha")
                .lastName("Patil")
                .email("asha@example.test")
                .mobile("9876543210")
                .password("enc")
                .role(RoleType.CITIZEN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .emailVerified(true)
                .mobileVerified(true)
                .addresses(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();

        citizenB = User.builder()
                .id(12L)
                .firstName("Vikram")
                .lastName("Joshi")
                .email("vikram@example.test")
                .mobile("9123456789")
                .password("enc")
                .role(RoleType.CITIZEN)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        officer = User.builder()
                .id(21L)
                .firstName("Ravi")
                .lastName("Kulkarni")
                .email("ravi@example.test")
                .mobile("9999999999")
                .password("enc")
                .role(RoleType.OFFICER)
                .department(roadsDept)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();

        activeComplaint = Complaint.builder()
                .id(101L)
                .complaintId("CMP-ACTIVE01")
                .title("Broken pothole")
                .description("Deep pothole near bus stand")
                .category(ComplaintCategoryType.ROAD)
                .priority(PriorityType.HIGH)
                .status(ComplaintStatusType.IN_PROGRESS)
                .latitude(18.52)
                .longitude(73.85)
                .locationHint("Main Road")
                .user(citizenA)
                .department(roadsDept)
                .complaintFiles(new ArrayList<>())
                .statusHistory(new ArrayList<>())
                .comments(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusDays(2))
                .updatedAt(LocalDateTime.now().minusHours(3))
                .build();

        resolvedComplaint = Complaint.builder()
                .id(102L)
                .complaintId("CMP-DONE01")
                .title("Streetlight repaired")
                .description("Dark corner near park")
                .category(ComplaintCategoryType.ELECTRICITY)
                .priority(PriorityType.MEDIUM)
                .status(ComplaintStatusType.RESOLVED)
                .latitude(18.53)
                .longitude(73.86)
                .user(citizenA)
                .department(roadsDept)
                .complaintFiles(new ArrayList<>())
                .statusHistory(new ArrayList<>())
                .comments(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusDays(5))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void paginatedOwnComplaintsReturnsPagedDtoAndRejectsInvalidSort() {
        when(userService.getCurrentUser()).thenReturn(citizenA);
        Page<Complaint> page = new PageImpl<>(List.of(activeComplaint), PageRequest.of(0, 10), 1);
        when(complaintRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);

        PagedResponse<CitizenComplaintResponse> response = complaintService.getMyComplaintsPaged(
                "pothole", ComplaintStatusType.IN_PROGRESS, PriorityType.HIGH, ComplaintCategoryType.ROAD,
                0, 10, "createdAt", "desc"
        );

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getComplaintId()).isEqualTo("CMP-ACTIVE01");
        assertThat(response.getPage().getTotalElements()).isEqualTo(1);
        assertThat(response.getPage().getSize()).isEqualTo(10);

        assertThatThrownBy(() -> complaintService.getMyComplaintsPaged(
                null, null, null, null, 0, 10, "user.password", "desc"
        )).isInstanceOf(BadRequestException.class);
    }

    @Test
    void citizenProfileUpdateAppliesAllowlistResetsMobileVerifiedAndBlocksDuplicateMobile() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(citizenA, null, citizenA.getAuthorities())
        );
        when(userRepository.findById(11L)).thenReturn(Optional.of(citizenA));
        when(userRepository.findByIdWithAddresses(11L)).thenReturn(Optional.of(citizenA));
        when(userRepository.existsByMobileAndIdNot("9000011111", 11L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        CitizenProfileUpdateRequest request = CitizenProfileUpdateRequest.builder()
                .firstName("  Asha  ")
                .middleName("R.")
                .lastName("Patil-K")
                .mobile("9000011111")
                .addresses(List.of(
                        CitizenAddressUpdateDto.builder()
                                .line1("12 MG Road")
                                .city("Pune")
                                .state("Maharashtra")
                                .pincode("411001")
                                .country("INDIA")
                                .build()
                ))
                .build();

        CitizenProfileResponseDto updated = userServiceImpl.updateCitizenProfile(request);

        assertThat(updated.getFirstName()).isEqualTo("Asha");
        assertThat(updated.getLastName()).isEqualTo("Patil-K");
        assertThat(updated.getMobile()).isEqualTo("9000011111");
        assertThat(updated.isMobileVerified()).isFalse();
        assertThat(updated.getRole()).isEqualTo(RoleType.CITIZEN);
        assertThat(updated.getAccountStatusType()).isEqualTo(AccountStatusType.ACTIVE);
        assertThat(updated.getAddresses()).hasSize(1);
        assertThat(updated.getAddresses().get(0).getCity()).isEqualTo("Pune");

        when(userRepository.existsByMobileAndIdNot("9123456789", 11L)).thenReturn(true);
        CitizenProfileUpdateRequest dupRequest = CitizenProfileUpdateRequest.builder()
                .firstName("Asha")
                .lastName("Patil")
                .mobile("9123456789")
                .build();
        assertThatThrownBy(() -> userServiceImpl.updateCitizenProfile(dupRequest))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already registered");
    }

    @Test
    void citizenTimelineExcludesInternalCommentsAndEnforcesOwnership() {
        when(complaintRepository.findByComplaintId("CMP-ACTIVE01")).thenReturn(Optional.of(activeComplaint));

        when(userService.getCurrentUser()).thenReturn(citizenB);
        assertThatThrownBy(() -> complaintService.getCitizenTimeline("CMP-ACTIVE01"))
                .isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(citizenA);
        when(complaintStatusHistoryRepository.findByComplaint_IdOrderByCreatedAtAsc(101L)).thenReturn(List.of(
                ComplaintStatusHistory.builder()
                        .id(1L)
                        .complaint(activeComplaint)
                        .status(ComplaintStatusType.PENDING)
                        .remarks("Complaint submitted")
                        .updatedBy(citizenA)
                        .createdAt(LocalDateTime.now().minusDays(2))
                        .build(),
                ComplaintStatusHistory.builder()
                        .id(2L)
                        .complaint(activeComplaint)
                        .status(ComplaintStatusType.IN_PROGRESS)
                        .remarks("Inspection scheduled")
                        .updatedBy(officer)
                        .createdAt(LocalDateTime.now().minusHours(5))
                        .build()
        ));
        when(complaintCommentRepository.findByComplaint_IdAndVisibleToCitizenTrueOrderByCreatedAtAsc(101L))
                .thenReturn(List.of(
                        ComplaintComment.builder()
                                .id(5L)
                                .complaint(activeComplaint)
                                .author(citizenA)
                                .message("Water started entering shop")
                                .visibleToCitizen(true)
                                .createdAt(LocalDateTime.now().minusHours(2))
                                .build(),
                        ComplaintComment.builder()
                                .id(6L)
                                .complaint(activeComplaint)
                                .author(officer)
                                .message("INTERNAL ONLY: High fraud heuristic check")
                                .visibleToCitizen(false)
                                .createdAt(LocalDateTime.now().minusHours(1))
                                .build()
                ));

        List<CitizenTimelineEventDto> timeline = complaintService.getCitizenTimeline("CMP-ACTIVE01");

        assertThat(timeline).hasSize(3);
        assertThat(timeline).extracting(CitizenTimelineEventDto::getMessage)
                .containsExactly("Complaint submitted", "Inspection scheduled", "Water started entering shop")
                .doesNotContain("INTERNAL ONLY: High fraud heuristic check");
        assertThat(timeline).extracting(CitizenTimelineEventDto::getActorRole)
                .containsExactly("CITIZEN", "DEPARTMENT", "CITIZEN");
    }

    @Test
    void citizenCommentCreationForcesVisibilityAndBlocksClosedComplaints() {
        TransactionSynchronizationManager.initSynchronization();
        when(userService.getCurrentUser()).thenReturn(citizenA);
        when(complaintRepository.findByComplaintId("CMP-ACTIVE01")).thenReturn(Optional.of(activeComplaint));
        when(complaintRepository.findByComplaintId("CMP-DONE01")).thenReturn(Optional.of(resolvedComplaint));
        when(complaintCommentRepository.save(any(ComplaintComment.class))).thenAnswer(inv -> {
            ComplaintComment saved = inv.getArgument(0);
            saved.setId(77L);
            return saved;
        });

        ComplaintCommentResponseDto created = complaintService.addCitizenComment(
                "CMP-ACTIVE01",
                CitizenCommentCreateRequest.builder().message("Please prioritize").build()
        );

        ArgumentCaptor<ComplaintComment> captor = ArgumentCaptor.forClass(ComplaintComment.class);
        verify(complaintCommentRepository).save(captor.capture());
        assertThat(captor.getValue().isVisibleToCitizen()).isTrue();
        assertThat(created.getMessage()).isEqualTo("Please prioritize");
        assertThat(created.isVisibleToCitizen()).isTrue();

        assertThatThrownBy(() -> complaintService.addCitizenComment(
                "CMP-DONE01",
                CitizenCommentCreateRequest.builder().message("Follow up").build()
        )).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("closed");
    }

    @Test
    void additionalEvidenceUploadValidatesFilesUploadsWithRollbackAndPersists() {
        TransactionSynchronizationManager.initSynchronization();
        when(userService.getCurrentUser()).thenReturn(citizenA);
        when(complaintRepository.findByComplaintId("CMP-ACTIVE01")).thenReturn(Optional.of(activeComplaint));
        when(complaintRepository.findByComplaintId("CMP-DONE01")).thenReturn(Optional.of(resolvedComplaint));

        MockMultipartFile validPng = new MockMultipartFile(
                "file", "proof.png", "image/png", new byte[]{1, 2, 3, 4}
        );
        when(cloudService.uploadFile(validPng))
                .thenReturn(new CloudUploadResult("https://cdn.example/proof.png", "pub-proof", "image"));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        ComplaintFileResponseDto uploaded = complaintService.addCitizenAttachment("CMP-ACTIVE01", validPng);

        assertThat(uploaded.getUrl()).isEqualTo("https://cdn.example/proof.png");
        assertThat(uploaded.getPublicId()).isEqualTo("pub-proof");
        assertThat(activeComplaint.getComplaintFiles()).hasSize(1);
        verify(complaintLifecycleService).registerRollbackCleanup("pub-proof", "image");

        MockMultipartFile invalidExe = new MockMultipartFile(
                "file", "bad.exe", "application/octet-stream", new byte[]{1, 2}
        );
        assertThatThrownBy(() -> complaintService.addCitizenAttachment("CMP-ACTIVE01", invalidExe))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Unsupported file type");

        assertThatThrownBy(() -> complaintService.addCitizenAttachment("CMP-DONE01", validPng))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("closed");
    }

    @Test
    void citizenFeedbackChecksResolvedDuplicateAndHandlesNullCommentSafely() {
        when(userService.getCurrentUser()).thenReturn(citizenA);
        when(complaintRepository.findByComplaintId("CMP-ACTIVE01")).thenReturn(Optional.of(activeComplaint));
        when(complaintRepository.findByComplaintId("CMP-DONE01")).thenReturn(Optional.of(resolvedComplaint));

        CitizenFeedbackRequestDto lowRatingNullComment = CitizenFeedbackRequestDto.builder()
                .rating(2)
                .comment(null)
                .build();

        assertThatThrownBy(() -> feedbackService.submitCitizenFeedback("CMP-ACTIVE01", lowRatingNullComment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("resolved");

        when(feedbackRepository.existsByComplaint_Id(102L)).thenReturn(false);
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(102L)).thenReturn(Optional.empty());
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(inv -> {
            Feedback fb = inv.getArgument(0);
            fb.setId(99L);
            return fb;
        });

        FeedbackResponseDto saved = feedbackService.submitCitizenFeedback("CMP-DONE01", lowRatingNullComment);
        assertThat(saved.getRating()).isEqualTo(2);
        assertThat(saved.getComment()).isNull();
        verify(notificationService).createAndSendToAdmins(
                eq(citizenA), eq(NotificationType.LOW_FEEDBACK_ALERT), any(), any(), any()
        );

        when(feedbackRepository.existsByComplaint_Id(102L)).thenReturn(true);
        assertThatThrownBy(() -> feedbackService.submitCitizenFeedback("CMP-DONE01", lowRatingNullComment))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already submitted");
    }

    @Test
    void notificationPaginationAndMarkAllReadWorkAndThrowNotFoundWhenMissing() {
        Notification unread = Notification.builder()
                .id(1L)
                .title("Status updated")
                .message("Complaint moved to IN_PROGRESS")
                .type(NotificationType.COMPLAINT_UPDATED)
                .readStatus(false)
                .user(citizenA)
                .build();

        when(notificationRepository.findByUserIdAndReadStatusFalse(eq(11L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(unread), PageRequest.of(0, 20), 1));

        PagedResponse<NotificationResponseDto> paged = notificationServiceImpl.getNotificationsForUserPaged(
                11L, true, 0, 20, "createdAt", "desc"
        );
        assertThat(paged.getContent()).hasSize(1);
        assertThat(paged.getContent().get(0).getReadStatus()).isFalse();

        when(notificationRepository.markAllAsReadByUserId(eq(11L), any(LocalDateTime.class))).thenReturn(3);
        when(notificationRepository.countByUserIdAndReadStatusFalse(11L)).thenReturn(0L);
        MarkAllReadResponseDto result = notificationServiceImpl.markAllAsRead(11L);
        assertThat(result.getUpdatedCount()).isEqualTo(3);
        assertThat(result.getUnreadCount()).isZero();

        when(notificationRepository.findByIdAndUserId(999L, 11L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> notificationServiceImpl.markAsRead(999L, 11L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
