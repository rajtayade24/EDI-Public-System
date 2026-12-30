package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.FeedbackRequestDto;
import com.projects.complaintManagementSystem.dto.request.UpdateComplaintStatusRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.ai.AiAnalysisResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.mapper.ComplaintDomainMapper;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.messaging.RabbitEventPublisher;
import com.projects.complaintManagementSystem.service.impl.ComplaintLifecycleServiceImpl;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.entity.OfficerProfile;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.entity.UserFcmToken;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.repository.AIAnalysisRepository;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import com.projects.complaintManagementSystem.repository.UserFcmTokenRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.EscalationRepository;
import com.projects.complaintManagementSystem.service.impl.ComplaintAssignmentServiceImpl;
import com.projects.complaintManagementSystem.service.impl.ComplaintServiceImpl;
import com.projects.complaintManagementSystem.service.impl.ComplaintStatusHistoryServiceImpl;
import com.projects.complaintManagementSystem.service.impl.FeedbackServiceImpl;
import com.projects.complaintManagementSystem.service.impl.UserServiceImpl;
import com.projects.complaintManagementSystem.util.PageableSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityOwnershipAndAiPolicyTest {

    @Mock private ComplaintRepository complaintRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private ComplaintAssignmentRepository complaintAssignmentRepository;
    @Mock private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock private AIAnalysisRepository aiAnalysisRepository;
    @Mock private EscalationRepository escalationRepository;
    @Mock private FeedbackRepository feedbackRepository;
    @Mock private UserFcmTokenRepository userFcmTokenRepository;
    @Mock private PythonAiService pythonAiService;
    @Mock private CloudService cloudService;
    @Mock private UserService userService;
    @Mock private NotificationService notificationService;
    @Mock private AuditLogService auditLogService;
    @Mock private RabbitEventPublisher rabbitEventPublisher;
    @Mock private ModelMapper modelMapper;

    @Spy private ComplaintSubResourceMapper complaintSubResourceMapper = new ComplaintSubResourceMapper();
    @Spy private ComplaintDomainMapper complaintDomainMapper = new ComplaintDomainMapper(complaintSubResourceMapper);

    @InjectMocks private ComplaintLifecycleServiceImpl complaintLifecycleService;
    @InjectMocks private ComplaintServiceImpl complaintService;
    @InjectMocks private UserServiceImpl userServiceImpl;
    @InjectMocks private FeedbackServiceImpl feedbackService;
    @InjectMocks private ComplaintStatusHistoryServiceImpl statusHistoryService;
    @InjectMocks private ComplaintAssignmentServiceImpl assignmentService;
    @InjectMocks private FcmService fcmService;

    private Department waterDept;
    private Department roadsDept;
    private User citizenA;
    private User citizenB;
    private User assignedOfficer;
    private User unassignedOfficer;
    private User waterAdmin;
    private User roadsAdmin;
    private User superAdmin;
    private Complaint waterComplaintOfCitizenA;

    @BeforeEach
    void setUp() {
        waterDept = Department.builder().id(10L).name("Water").build();
        roadsDept = Department.builder().id(20L).name("Roads").build();

        citizenA = buildUser(1L, RoleType.CITIZEN, null);
        citizenB = buildUser(2L, RoleType.CITIZEN, null);
        assignedOfficer = buildUser(3L, RoleType.OFFICER, waterDept);
        unassignedOfficer = buildUser(4L, RoleType.OFFICER, waterDept);
        waterAdmin = buildUser(5L, RoleType.DEPARTMENT_ADMIN, waterDept);
        roadsAdmin = buildUser(6L, RoleType.DEPARTMENT_ADMIN, roadsDept);
        superAdmin = buildUser(7L, RoleType.SUPER_ADMIN, null);

        ReflectionTestUtils.setField(complaintService, "complaintLifecycleService", complaintLifecycleService);
        ReflectionTestUtils.setField(statusHistoryService, "complaintLifecycleService", complaintLifecycleService);
        ReflectionTestUtils.setField(assignmentService, "complaintLifecycleService", complaintLifecycleService);

        waterComplaintOfCitizenA = Complaint.builder()
                .id(100L)
                .complaintId("CMP-100")
                .title("Burst water main")
                .description("Heavy leakage")
                .user(citizenA)
                .department(waterDept)
                .status(ComplaintStatusType.IN_PROGRESS)
                .priority(PriorityType.HIGH)
                .category(ComplaintCategoryType.WATER)
                .latitude(18.52)
                .longitude(73.85)
                .build();
    }

    @Test
    void citizenBCannotAccessOrDeleteCitizenAComplaint() {
        when(userService.getCurrentUser()).thenReturn(citizenB);
        when(complaintRepository.findByComplaintId("CMP-100")).thenReturn(Optional.of(waterComplaintOfCitizenA));

        assertThatThrownBy(() -> complaintService.getComplaintByComplaintIdForCitizen("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> complaintService.getComplaintTrackingDetailsForCitizen("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> complaintService.deleteComplaintByComplaintId("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void citizenBCannotSubmitOrReadCitizenAFeedbackOrHistory() {
        when(userService.getCurrentUser()).thenReturn(citizenB);
        when(complaintRepository.findById(100L)).thenReturn(Optional.of(waterComplaintOfCitizenA));
        lenient().when(complaintRepository.findByComplaintId("CMP-100")).thenReturn(Optional.of(waterComplaintOfCitizenA));
        lenient().when(feedbackRepository.findByComplaint_Id(100L)).thenReturn(Optional.of(
                Feedback.builder().id(1L).complaint(waterComplaintOfCitizenA).user(citizenA).rating(5).build()
        ));

        FeedbackRequestDto req = new FeedbackRequestDto();
        req.setComplaintId(100L);
        req.setRating(5);

        assertThatThrownBy(() -> feedbackService.submitFeedback(req))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> feedbackService.getFeedbackByComplaint(100L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> statusHistoryService.getHistoryByComplaintId("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void unassignedOfficerCannotModifyOrInspectUnassignedComplaint() {
        when(userService.getCurrentUser()).thenReturn(unassignedOfficer);
        when(complaintRepository.findByComplaintId("CMP-100")).thenReturn(Optional.of(waterComplaintOfCitizenA));
        lenient().when(complaintRepository.findById(100L)).thenReturn(Optional.of(waterComplaintOfCitizenA));
        ComplaintAssignment activeAssignment = ComplaintAssignment.builder()
                .complaint(waterComplaintOfCitizenA)
                .officer(assignedOfficer)
                .active(true)
                .build();
        lenient().when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(100L))
                .thenReturn(Optional.of(activeAssignment));
        lenient().when(complaintAssignmentRepository.findByComplaint_Id(100L))
                .thenReturn(Optional.of(activeAssignment));

        UpdateComplaintStatusRequest req = new UpdateComplaintStatusRequest(ComplaintStatusType.RESOLVED, "Done", null);

        assertThatThrownBy(() -> complaintService.updateComplaintStatusForOfficer("CMP-100", req))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> assignmentService.getAssignmentByComplaintId(100L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> statusHistoryService.getHistoryByComplaintId("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void departmentAdminCannotAccessOrModifyAnotherDepartment() {
        when(userService.getCurrentUser()).thenReturn(roadsAdmin);
        when(complaintRepository.findByComplaintId("CMP-100")).thenReturn(Optional.of(waterComplaintOfCitizenA));
        lenient().when(complaintRepository.findById(100L)).thenReturn(Optional.of(waterComplaintOfCitizenA));

        UpdateComplaintStatusRequest req = new UpdateComplaintStatusRequest(ComplaintStatusType.RESOLVED, "Closed", null);

        assertThatThrownBy(() -> complaintService.getComplaintByComplaintIdForDepartmentAdmin("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> complaintService.updateComplaintStatusForAdmin("CMP-100", req))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> statusHistoryService.getHistoryByComplaintId("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void fcmTokenRemovalIsRestrictedToOwner() {
        when(userService.getCurrentUser()).thenReturn(citizenB);
        when(userFcmTokenRepository.findByToken("token-owned-by-a"))
                .thenReturn(Optional.of(UserFcmToken.builder()
                        .id(55L)
                        .token("token-owned-by-a")
                        .userId(citizenA.getId())
                        .deviceType("WEB")
                        .build()));

        assertThatThrownBy(() -> fcmService.removeToken("token-owned-by-a"))
                .isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(citizenA);
        fcmService.removeToken("token-owned-by-a");
        verify(userFcmTokenRepository).deleteByToken("token-owned-by-a");
    }

    @Test
    void superAdminAllowedToInspectFeedbackAcrossDepartments() {
        when(userService.getCurrentUser()).thenReturn(superAdmin);
        when(feedbackRepository.findByComplaint_Id(100L)).thenReturn(Optional.of(
                Feedback.builder().id(1L).complaint(waterComplaintOfCitizenA).user(citizenA).rating(4).comment("Good").build()
        ));

        var dto = feedbackService.getFeedbackByComplaint(100L);
        assertThat(dto.getRating()).isEqualTo(4);
    }

    @Test
    void aiRejectedStatusNeverAutoRejectsComplaint() {
        AiAnalysisResponse rejectedSuggestion = AiAnalysisResponse.builder()
                .status("REJECTED")
                .fraudLevel("HIGH_RISK")
                .fraudScore(95)
                .build();

        ComplaintStatusType mappedFromRejected = ReflectionTestUtils.invokeMethod(
                complaintService, "mapStatus", rejectedSuggestion);
        ComplaintStatusType mappedFromOpen = ReflectionTestUtils.invokeMethod(
                complaintService, "mapStatus", AiAnalysisResponse.builder().status("OPEN").build());

        assertThat(mappedFromRejected).isEqualTo(ComplaintStatusType.UNDER_REVIEW);
        assertThat(mappedFromRejected).isNotEqualTo(ComplaintStatusType.REJECTED);
        assertThat(mappedFromOpen).isEqualTo(ComplaintStatusType.PENDING);
    }

    @Test
    void pageableSupportClampsSizeAndRejectsUnsupportedSortField() {
        Pageable clamped = PageableSupport.createPageable(
                -2, 500, "createdAt", "desc", Map.of("createdAt", "createdAt"), "createdAt");

        assertThat(clamped.getPageNumber()).isEqualTo(0);
        assertThat(clamped.getPageSize()).isEqualTo(PageableSupport.MAX_PAGE_SIZE);

        assertThatThrownBy(() -> PageableSupport.createPageable(
                0, 10, "password", "desc", Map.of("createdAt", "createdAt"), "createdAt"))
                .isInstanceOf(BadRequestException.class);

        assertThatThrownBy(() -> PageableSupport.createPageable(
                0, 10, "createdAt", "sideways", Map.of("createdAt", "createdAt"), "createdAt"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void feedbackServiceAndAssignmentServiceCheckCrossDepartmentAdminAccess() {
        when(userService.getCurrentUser()).thenReturn(roadsAdmin);
        when(feedbackRepository.findByComplaint_Id(100L)).thenReturn(Optional.of(
                Feedback.builder().id(1L).complaint(waterComplaintOfCitizenA).user(citizenA).rating(5).build()
        ));
        when(complaintAssignmentRepository.findById(88L)).thenReturn(Optional.of(
                ComplaintAssignment.builder().id(88L).complaint(waterComplaintOfCitizenA).officer(assignedOfficer).active(true).build()
        ));

        assertThatThrownBy(() -> feedbackService.getFeedbackByComplaint(100L))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> assignmentService.deleteAssignment(88L))
                .isInstanceOf(AccessDeniedException.class);

        // Same-department admin is allowed to delete assignment in own department
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        assignmentService.deleteAssignment(88L);
        verify(complaintAssignmentRepository).delete(org.mockito.ArgumentMatchers.any(ComplaintAssignment.class));
    }

    @Test
    void departmentAdminCannotInspectOfficerInAnotherDepartmentAndUnauthenticatedThrows() {
        try {
            SecurityContextHolder.clearContext();
            assertThatThrownBy(() -> userServiceImpl.getCurrentUser())
                    .isInstanceOf(AuthenticationCredentialsNotFoundException.class);

            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(roadsAdmin, null, roadsAdmin.getAuthorities())
            );
            assignedOfficer.setOfficerProfile(OfficerProfile.builder().id(30L).user(assignedOfficer).build());
            lenient().when(userRepository.findById(6L)).thenReturn(Optional.of(roadsAdmin));
            when(userRepository.findById(3L)).thenReturn(Optional.of(assignedOfficer));

            assertThatThrownBy(() -> userServiceImpl.getOfficerById(3L))
                    .isInstanceOf(AccessDeniedException.class);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void complaintHistoryReturnsDtosAndEnforcesOwnership() {
        when(complaintRepository.findByComplaintId("CMP-100")).thenReturn(Optional.of(waterComplaintOfCitizenA));

        when(userService.getCurrentUser()).thenReturn(citizenB);
        assertThatThrownBy(() -> complaintService.getComplaintHistory("CMP-100"))
                .isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(citizenA);
        when(complaintStatusHistoryRepository.findByComplaintIdOrderByCreatedAtDesc(100L)).thenReturn(List.of(
                ComplaintStatusHistory.builder()
                        .id(9L)
                        .complaint(waterComplaintOfCitizenA)
                        .status(ComplaintStatusType.IN_PROGRESS)
                        .remarks("Assigned to crew")
                        .updatedBy(assignedOfficer)
                        .build()
        ));

        List<ComplaintStatusHistoryResponse> history = complaintService.getComplaintHistory("CMP-100");
        assertThat(history).hasSize(1);
        assertThat(history.get(0)).isInstanceOf(ComplaintStatusHistoryResponse.class);
        assertThat(history.get(0).getStatus()).isEqualTo("IN_PROGRESS");
        assertThat(history.get(0).getRemarks()).isEqualTo("Assigned to crew");
    }

    private User buildUser(Long id, RoleType role, Department department) {
        return User.builder()
                .id(id)
                .firstName("User")
                .lastName(role.name())
                .email("u" + id + "@example.test")
                .mobile("900000000" + id)
                .password("encoded")
                .role(role)
                .department(department)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
    }
}
