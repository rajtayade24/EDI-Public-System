package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.AssignComplaintRequest;
import com.projects.complaintManagementSystem.dto.request.BulkAssignRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintEscalationRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintPriorityUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerCommentCreateRequest;
import com.projects.complaintManagementSystem.dto.response.complaint.BulkAssignResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintAssignmentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintCommentResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.DepartmentAdminComplaintResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationResponseDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.DepartmentPerformanceReportDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.OfficerWorkloadSummaryDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.ComplaintComment;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.Escalation;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.AssignmentType;
import com.projects.complaintManagementSystem.enums.CommentVisibilityType;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EscalationLevel;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.mapper.ComplaintDomainMapper;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.messaging.RabbitEventPublisher;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.messaging.dto.PushNotificationEvent;
import com.projects.complaintManagementSystem.repository.AIAnalysisRepository;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintCommentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.EscalationRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.service.impl.ComplaintAssignmentServiceImpl;
import com.projects.complaintManagementSystem.service.impl.ComplaintLifecycleServiceImpl;
import com.projects.complaintManagementSystem.service.impl.ComplaintServiceImpl;
import com.projects.complaintManagementSystem.service.impl.DepartmentAdminDashboardServiceImpl;
import com.projects.complaintManagementSystem.service.impl.OfficerDashboardServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfficerAdminPhase6Test {

    @Mock private ComplaintRepository complaintRepository;
    @Mock private ComplaintAssignmentRepository complaintAssignmentRepository;
    @Mock private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock private ComplaintCommentRepository complaintCommentRepository;
    @Mock private EscalationRepository escalationRepository;
    @Mock private AIAnalysisRepository aiAnalysisRepository;
    @Mock private FeedbackRepository feedbackRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private UserService userService;
    @Mock private NotificationService notificationService;
    @Mock private CloudService cloudService;
    @Mock private RabbitEventPublisher rabbitEventPublisher;
    @Mock private ComplaintLifecycleService complaintLifecycleService;

    @Spy private ComplaintSubResourceMapper subResourceMapper = new ComplaintSubResourceMapper();
    @Spy private ComplaintDomainMapper domainMapper = new ComplaintDomainMapper(subResourceMapper);

    @InjectMocks private ComplaintServiceImpl complaintService;
    @InjectMocks private ComplaintAssignmentServiceImpl assignmentService;
    @InjectMocks private ComplaintLifecycleServiceImpl lifecycleService;
    @InjectMocks private OfficerDashboardServiceImpl officerDashboardService;
    @InjectMocks private DepartmentAdminDashboardServiceImpl departmentAdminDashboardService;

    private Department waterDept;
    private Department roadsDept;
    private User citizen;
    private User waterOfficer;
    private User roadsOfficer;
    private User inactiveOfficer;
    private User waterAdmin;
    private User roadsAdmin;
    private User superAdmin;
    private Complaint waterComplaint;
    private Complaint roadsComplaint;
    private Complaint resolvedComplaint;
    private ComplaintAssignment waterActiveAssignment;

    @BeforeEach
    void setUp() {
        waterDept = Department.builder().id(10L).name("Water").build();
        roadsDept = Department.builder().id(20L).name("Roads").build();

        citizen = buildUser(1L, "Asha", "Citizen", RoleType.CITIZEN, null, AccountStatusType.ACTIVE);
        waterOfficer = buildUser(2L, "Ravi", "WaterOff", RoleType.OFFICER, waterDept, AccountStatusType.ACTIVE);
        roadsOfficer = buildUser(3L, "Meena", "RoadsOff", RoleType.OFFICER, roadsDept, AccountStatusType.ACTIVE);
        inactiveOfficer = buildUser(4L, "Former", "Officer", RoleType.OFFICER, waterDept, AccountStatusType.BLOCKED);
        waterAdmin = buildUser(5L, "Suresh", "WaterAdmin", RoleType.DEPARTMENT_ADMIN, waterDept, AccountStatusType.ACTIVE);
        roadsAdmin = buildUser(6L, "Anita", "RoadsAdmin", RoleType.DEPARTMENT_ADMIN, roadsDept, AccountStatusType.ACTIVE);
        superAdmin = buildUser(7L, "Chief", "SuperAdmin", RoleType.SUPER_ADMIN, null, AccountStatusType.ACTIVE);

        waterComplaint = Complaint.builder()
                .id(101L)
                .complaintId("CMP-WATER1")
                .title("Broken water main")
                .description("Pipe burst on 4th street")
                .category(ComplaintCategoryType.WATER)
                .priority(PriorityType.MEDIUM)
                .status(ComplaintStatusType.IN_PROGRESS)
                .latitude(18.5)
                .longitude(73.8)
                .user(citizen)
                .department(waterDept)
                .complaintFiles(new ArrayList<>())
                .statusHistory(new ArrayList<>())
                .comments(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusDays(2))
                .build();

        roadsComplaint = Complaint.builder()
                .id(102L)
                .complaintId("CMP-ROADS1")
                .title("Deep pothole")
                .description("Highway exit pothole")
                .category(ComplaintCategoryType.ROAD)
                .priority(PriorityType.HIGH)
                .status(ComplaintStatusType.PENDING)
                .latitude(18.51)
                .longitude(73.82)
                .user(citizen)
                .department(roadsDept)
                .complaintFiles(new ArrayList<>())
                .statusHistory(new ArrayList<>())
                .comments(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusDays(1))
                .build();

        resolvedComplaint = Complaint.builder()
                .id(103L)
                .complaintId("CMP-CLOSED1")
                .title("Fixed leak")
                .description("Already done")
                .category(ComplaintCategoryType.WATER)
                .priority(PriorityType.LOW)
                .status(ComplaintStatusType.RESOLVED)
                .latitude(18.5)
                .longitude(73.8)
                .user(citizen)
                .department(waterDept)
                .createdAt(LocalDateTime.now().minusDays(4))
                .build();

        waterActiveAssignment = ComplaintAssignment.builder()
                .id(501L)
                .complaint(waterComplaint)
                .officer(waterOfficer)
                .active(true)
                .assignmentType(AssignmentType.MANUAL)
                .assignmentStatus(AssignmentStatusType.ACCEPTED)
                .assignedAt(LocalDateTime.now().minusHours(10))
                .dueAt(LocalDateTime.now().minusHours(1))
                .build();
    }

    @AfterEach
    void cleanupSync() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void officerWorkloadSummaryComputesCountsAndRejectsNonOfficer() {
        when(userService.getCurrentUser()).thenReturn(citizen);
        assertThatThrownBy(() -> officerDashboardService.getWorkloadSummary())
                .isInstanceOf(AccessDeniedException.class);

        ComplaintAssignment completed = ComplaintAssignment.builder()
                .id(502L)
                .complaint(resolvedComplaint)
                .officer(waterOfficer)
                .active(false)
                .assignmentStatus(AssignmentStatusType.COMPLETED)
                .assignedAt(LocalDateTime.now().minusHours(24))
                .closedAt(LocalDateTime.now().minusHours(12))
                .build();

        when(userService.getCurrentUser()).thenReturn(waterOfficer);
        when(complaintAssignmentRepository.findByOfficer_IdOrderByAssignedAtDesc(2L))
                .thenReturn(List.of(waterActiveAssignment, completed));

        OfficerWorkloadSummaryDto summary = officerDashboardService.getWorkloadSummary();

        assertThat(summary.getOfficerId()).isEqualTo(2L);
        assertThat(summary.getDepartmentName()).isEqualTo("Water");
        assertThat(summary.getTotalAssigned()).isEqualTo(2L);
        assertThat(summary.getActiveAssignments()).isEqualTo(1L);
        assertThat(summary.getCompletedAssignments()).isEqualTo(1L);
        assertThat(summary.getOverdueAssignments()).isEqualTo(1L);
        assertThat(summary.getAverageResolutionHours()).isGreaterThan(0.0);
    }

    @Test
    void officerCommentsEnforceAssignmentAndExplicitVisibilityType() {
        TransactionSynchronizationManager.initSynchronization();
        when(complaintRepository.findByComplaintId("CMP-WATER1")).thenReturn(Optional.of(waterComplaint));
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L))
                .thenReturn(Optional.of(waterActiveAssignment));

        // Different officer denied
        when(userService.getCurrentUser()).thenReturn(roadsOfficer);
        assertThatThrownBy(() -> complaintService.addOfficerComment(
                "CMP-WATER1",
                OfficerCommentCreateRequest.builder()
                        .message("Checking")
                        .visibility(CommentVisibilityType.INTERNAL)
                        .build()
        )).isInstanceOf(AccessDeniedException.class);

        // Assigned officer adding INTERNAL vs CITIZEN_VISIBLE note
        when(userService.getCurrentUser()).thenReturn(waterOfficer);
        when(complaintCommentRepository.save(any(ComplaintComment.class))).thenAnswer(inv -> {
            ComplaintComment c = inv.getArgument(0);
            c.setId(88L);
            return c;
        });

        ComplaintCommentResponseDto internalNote = complaintService.addOfficerComment(
                "CMP-WATER1",
                OfficerCommentCreateRequest.builder()
                        .message("Need specialized valve wrench")
                        .visibility(CommentVisibilityType.INTERNAL)
                        .build()
        );
        assertThat(internalNote.isVisibleToCitizen()).isFalse();

        ComplaintCommentResponseDto publicNote = complaintService.addOfficerComment(
                "CMP-WATER1",
                OfficerCommentCreateRequest.builder()
                        .message("Crew scheduled for morning repair")
                        .visibility(CommentVisibilityType.CITIZEN_VISIBLE)
                        .build()
        );
        assertThat(publicNote.isVisibleToCitizen()).isTrue();
    }

    @Test
    void lifecycleResolutionRequiresRemarksOnResolveRejectAndValidatesEvidence() {
        when(complaintRepository.findByComplaintId("CMP-WATER1")).thenReturn(Optional.of(waterComplaint));
        when(userService.getCurrentUser()).thenReturn(waterOfficer);
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L))
                .thenReturn(Optional.of(waterActiveAssignment));

        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-WATER1",
                ComplaintStatusUpdateRequest.builder()
                        .status(ComplaintStatusType.RESOLVED)
                        .remarks("   ")
                        .build(),
                null
        )).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Remarks are required");

        MockMultipartFile badEvidence = new MockMultipartFile(
                "image", "script.sh", "text/plain", "echo hi".getBytes()
        );
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-WATER1",
                ComplaintStatusUpdateRequest.builder()
                        .status(ComplaintStatusType.RESOLVED)
                        .remarks("Valve fixed")
                        .build(),
                badEvidence
        )).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Unsupported evidence file type");

        // Invalid transition from terminal status
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-CLOSED1",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.IN_PROGRESS).build(),
                null
        )).isInstanceOf(RuntimeException.class);
    }

    @Test
    void adminUnifiedFilteringReturnsDepartmentPagedComplaintsWithExtendedFilters() {
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        Page<Complaint> mockPage = new PageImpl<>(List.of(waterComplaint), PageRequest.of(0, 10), 1);
        when(complaintRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(mockPage);
        lenient().when(aiAnalysisRepository.findByComplaint_Id(101L)).thenReturn(Optional.empty());
        lenient().when(complaintAssignmentRepository.findByComplaint_Id(101L)).thenReturn(Optional.of(waterActiveAssignment));

        Page<DepartmentAdminComplaintResponse> result = complaintService.getComplaintsOfCurrentUserDepartment(
                "water",
                PriorityType.MEDIUM,
                ComplaintStatusType.IN_PROGRESS,
                ComplaintCategoryType.WATER,
                2L,
                true,
                true,
                0,
                10,
                "createdAt",
                "desc"
        );

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getComplaintId()).isEqualTo("CMP-WATER1");
    }

    @Test
    void manualAssignmentEnforcesCrossDepartmentInactiveOfficerAndDuplicateRules() {
        when(complaintRepository.findByComplaintId("CMP-WATER1")).thenReturn(Optional.of(waterComplaint));
        when(complaintRepository.findByComplaintId("CMP-ROADS1")).thenReturn(Optional.of(roadsComplaint));
        when(userRepository.findById(2L)).thenReturn(Optional.of(waterOfficer));
        when(userRepository.findById(3L)).thenReturn(Optional.of(roadsOfficer));
        when(userRepository.findById(4L)).thenReturn(Optional.of(inactiveOfficer));
        when(userRepository.findById(1L)).thenReturn(Optional.of(citizen));

        when(userService.getCurrentUser()).thenReturn(waterAdmin);

        // Cross-department complaint denied
        assertThatThrownBy(() -> assignmentService.assignComplaintManually(
                "CMP-ROADS1", AssignComplaintRequest.builder().officerId(3L).build()
        )).isInstanceOf(AccessDeniedException.class);

        // Cross-department officer denied
        assertThatThrownBy(() -> assignmentService.assignComplaintManually(
                "CMP-WATER1", AssignComplaintRequest.builder().officerId(3L).build()
        )).isInstanceOf(AccessDeniedException.class);

        // Non-officer denied
        assertThatThrownBy(() -> assignmentService.assignComplaintManually(
                "CMP-WATER1", AssignComplaintRequest.builder().officerId(1L).build()
        )).isInstanceOf(IllegalArgumentException.class);

        // Inactive officer denied
        assertThatThrownBy(() -> assignmentService.assignComplaintManually(
                "CMP-WATER1", AssignComplaintRequest.builder().officerId(4L).build()
        )).isInstanceOf(IllegalStateException.class);

        // Duplicate active assignment to same officer denied
        when(complaintAssignmentRepository.findByComplaint_IdAndOfficer_IdAndActiveTrue(101L, 2L))
                .thenReturn(Optional.of(waterActiveAssignment));
        assertThatThrownBy(() -> assignmentService.assignComplaintManually(
                "CMP-WATER1", AssignComplaintRequest.builder().officerId(2L).build()
        )).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already assigned");
    }

    @Test
    void bulkAssignmentReportsPartialFailuresSafely() {
        User waterOfficerTwo = buildUser(8L, "Kiran", "SecondOff", RoleType.OFFICER, waterDept, AccountStatusType.ACTIVE);
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        when(complaintRepository.findByComplaintId("CMP-WATER1")).thenReturn(Optional.of(waterComplaint));
        when(complaintRepository.findByComplaintId("CMP-ROADS1")).thenReturn(Optional.of(roadsComplaint));
        when(complaintRepository.findByComplaintId("CMP-MISSING")).thenReturn(Optional.empty());
        when(userRepository.findById(8L)).thenReturn(Optional.of(waterOfficerTwo));
        when(userRepository.findById(3L)).thenReturn(Optional.of(roadsOfficer));
        when(complaintAssignmentRepository.findByComplaint_IdAndOfficer_IdAndActiveTrue(101L, 8L))
                .thenReturn(Optional.empty());
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L))
                .thenReturn(Optional.of(waterActiveAssignment));
        when(complaintAssignmentRepository.save(any(ComplaintAssignment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        BulkAssignRequest batch = BulkAssignRequest.builder()
                .items(List.of(
                        BulkAssignRequest.BulkAssignItemRequest.builder().complaintId("CMP-WATER1").officerId(8L).remarks("Reassign").build(),
                        BulkAssignRequest.BulkAssignItemRequest.builder().complaintId("CMP-WATER1").officerId(8L).build(), // duplicate in batch
                        BulkAssignRequest.BulkAssignItemRequest.builder().complaintId("CMP-ROADS1").officerId(3L).build(), // cross-department
                        BulkAssignRequest.BulkAssignItemRequest.builder().complaintId("CMP-MISSING").officerId(8L).build() // not found
                ))
                .build();

        BulkAssignResponseDto result = assignmentService.bulkAssign(batch);

        assertThat(result.getTotalRequested()).isEqualTo(4);
        assertThat(result.getSucceededCount()).isEqualTo(1);
        assertThat(result.getFailedCount()).isEqualTo(3);
        assertThat(result.getResults().get(0).isSuccess()).isTrue();
        assertThat(result.getResults().get(1).getErrorCode()).isEqualTo("DUPLICATE_OR_INVALID_ITEM");
        assertThat(result.getResults().get(2).getErrorCode()).isEqualTo("ACCESS_DENIED");
        assertThat(result.getResults().get(3).getErrorCode()).isEqualTo("RESOURCE_NOT_FOUND");
    }

    @Test
    void escalationEnforcesScopeClosedStateAndUniqueUpgradeRules() {
        TransactionSynchronizationManager.initSynchronization();
        when(complaintRepository.findByComplaintId("CMP-WATER1")).thenReturn(Optional.of(waterComplaint));
        when(complaintRepository.findByComplaintId("CMP-CLOSED1")).thenReturn(Optional.of(resolvedComplaint));

        // Cross-department admin denied
        when(userService.getCurrentUser()).thenReturn(roadsAdmin);
        assertThatThrownBy(() -> complaintService.escalateComplaint(
                "CMP-WATER1",
                ComplaintEscalationRequest.builder().level(EscalationLevel.LEVEL_1).reason("Delay").build()
        )).isInstanceOf(AccessDeniedException.class);

        // Closed complaint denied
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        assertThatThrownBy(() -> complaintService.escalateComplaint(
                "CMP-CLOSED1",
                ComplaintEscalationRequest.builder().level(EscalationLevel.LEVEL_1).reason("Delay").build()
        )).isInstanceOf(IllegalStateException.class);

        // Existing LEVEL_1 blocks duplicate LEVEL_1, allows LEVEL_2 upgrade
        Escalation existing = Escalation.builder()
                .id(71L).complaint(waterComplaint).level(EscalationLevel.LEVEL_1).reason("Initial").build();
        when(escalationRepository.findByComplaint_Id(101L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> complaintService.escalateComplaint(
                "CMP-WATER1",
                ComplaintEscalationRequest.builder().level(EscalationLevel.LEVEL_1).reason("Repeat").build()
        )).isInstanceOf(IllegalStateException.class);

        when(userRepository.findById(7L)).thenReturn(Optional.of(superAdmin));
        when(escalationRepository.save(any(Escalation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        EscalationResponseDto escalated = complaintService.escalateComplaint(
                "CMP-WATER1",
                ComplaintEscalationRequest.builder()
                        .level(EscalationLevel.LEVEL_2)
                        .escalatedToUserId(7L)
                        .reason("Critical SLA breach")
                        .build()
        );

        assertThat(escalated.getLevel()).isEqualTo("LEVEL_2");
        assertThat(escalated.getReason()).isEqualTo("Critical SLA breach");
        verify(complaintStatusHistoryRepository).save(any(ComplaintStatusHistory.class));
    }

    @Test
    void priorityUpdateWritesHistoryAndAuditAndDeniesCrossDepartment() {
        TransactionSynchronizationManager.initSynchronization();
        when(complaintRepository.findByComplaintId("CMP-WATER1")).thenReturn(Optional.of(waterComplaint));

        when(userService.getCurrentUser()).thenReturn(roadsAdmin);
        assertThatThrownBy(() -> complaintService.updateComplaintPriority(
                "CMP-WATER1",
                ComplaintPriorityUpdateRequest.builder().priority(PriorityType.HIGH).reason("School nearby").build()
        )).isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        assertThatThrownBy(() -> complaintService.updateComplaintPriority(
                "CMP-WATER1",
                ComplaintPriorityUpdateRequest.builder().priority(PriorityType.MEDIUM).reason("No change").build()
        )).isInstanceOf(IllegalStateException.class);

        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));
        DepartmentAdminComplaintResponse updated = complaintService.updateComplaintPriority(
                "CMP-WATER1",
                ComplaintPriorityUpdateRequest.builder().priority(PriorityType.HIGH).reason("Flooding hazard").build()
        );

        assertThat(updated.getPriority()).isEqualTo("HIGH");
        ArgumentCaptor<ComplaintStatusHistory> historyCaptor = ArgumentCaptor.forClass(ComplaintStatusHistory.class);
        verify(complaintStatusHistoryRepository).save(historyCaptor.capture());
        assertThat(historyCaptor.getValue().getRemarks()).contains("MEDIUM to HIGH").contains("Flooding hazard");
    }

    @Test
    void departmentPerformanceReportEnforcesScopeAndComputesMetrics() {
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        // Cross-department request denied for DEPARTMENT_ADMIN
        assertThatThrownBy(() -> departmentAdminDashboardService.getPerformanceReport(20L, null, null))
                .isInstanceOf(AccessDeniedException.class);

        // Invalid date window denied
        assertThatThrownBy(() -> departmentAdminDashboardService.getPerformanceReport(
                10L, LocalDateTime.now(), LocalDateTime.now().minusDays(1)
        )).isInstanceOf(BadRequestException.class);

        when(complaintRepository.findByDepartment_IdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(waterComplaint, resolvedComplaint));
        when(complaintAssignmentRepository.findByComplaint_Department_IdOrderByAssignedAtDesc(10L))
                .thenReturn(List.of(waterActiveAssignment));
        when(complaintStatusHistoryRepository.findByComplaint_Department_IdOrderByCreatedAtAsc(10L))
                .thenReturn(List.of());
        when(feedbackRepository.findByComplaint_Department_Id(10L))
                .thenReturn(List.of(Feedback.builder().id(1L).complaint(resolvedComplaint).user(citizen).rating(5).createdAt(LocalDateTime.now()).build()));
        when(userRepository.countByRoleAndDepartment_Id(RoleType.OFFICER, 10L)).thenReturn(3L);
        when(userRepository.countByRoleAndDepartment_IdAndAccountStatusType(RoleType.OFFICER, 10L, AccountStatusType.ACTIVE)).thenReturn(2L);

        DepartmentPerformanceReportDto report = departmentAdminDashboardService.getPerformanceReport(null, null, null);
        assertThat(report.getDepartmentId()).isEqualTo(10L);
        assertThat(report.getDepartmentName()).isEqualTo("Water");
        assertThat(report.getTotalComplaints()).isEqualTo(2L);
        assertThat(report.getResolvedComplaints()).isEqualTo(1L);
        assertThat(report.getResolutionRatePercent()).isEqualTo(50.0);
        assertThat(report.getOverdueAssignments()).isEqualTo(1L);
        assertThat(report.getAverageFeedbackRating()).isEqualTo(5.0);
        assertThat(report.getTotalOfficers()).isEqualTo(3L);
        assertThat(report.getActiveOfficers()).isEqualTo(2L);

        // Super Admin can request departmentId=20 explicitly
        when(userService.getCurrentUser()).thenReturn(superAdmin);
        when(departmentRepository.findById(20L)).thenReturn(Optional.of(roadsDept));
        when(complaintRepository.findByDepartment_IdOrderByCreatedAtDesc(20L)).thenReturn(List.of(roadsComplaint));
        when(complaintAssignmentRepository.findByComplaint_Department_IdOrderByAssignedAtDesc(20L)).thenReturn(List.of());
        when(complaintStatusHistoryRepository.findByComplaint_Department_IdOrderByCreatedAtAsc(20L)).thenReturn(List.of());
        when(feedbackRepository.findByComplaint_Department_Id(20L)).thenReturn(List.of());
        when(userRepository.countByRoleAndDepartment_Id(RoleType.OFFICER, 20L)).thenReturn(1L);
        when(userRepository.countByRoleAndDepartment_IdAndAccountStatusType(RoleType.OFFICER, 20L, AccountStatusType.ACTIVE)).thenReturn(1L);

        DepartmentPerformanceReportDto roadsReport = departmentAdminDashboardService.getPerformanceReport(20L, null, null);
        assertThat(roadsReport.getDepartmentName()).isEqualTo("Roads");
        assertThat(roadsReport.getTotalComplaints()).isEqualTo(1L);
    }

    private User buildUser(Long id, String first, String last, RoleType role, Department dept, AccountStatusType status) {
        return User.builder()
                .id(id)
                .firstName(first)
                .lastName(last)
                .email(first.toLowerCase() + "@example.test")
                .mobile("90000000" + id)
                .password("enc")
                .role(role)
                .department(dept)
                .accountStatusType(status)
                .build();
    }
}
