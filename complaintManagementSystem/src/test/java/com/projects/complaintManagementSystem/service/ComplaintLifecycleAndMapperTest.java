package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.request.ComplaintAttachmentMetadataDto;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusHistoryRequestDto;
import com.projects.complaintManagementSystem.dto.request.ComplaintStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.CloudUploadResult;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintDetailResponseDto;
import com.projects.complaintManagementSystem.dto.response.complaint.ComplaintStatusHistoryResponse;
import com.projects.complaintManagementSystem.entity.AIAnalysis;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.ComplaintAssignment;
import com.projects.complaintManagementSystem.entity.ComplaintComment;
import com.projects.complaintManagementSystem.entity.ComplaintFile;
import com.projects.complaintManagementSystem.entity.ComplaintStatusHistory;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.Escalation;
import com.projects.complaintManagementSystem.entity.Feedback;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.AssignmentStatusType;
import com.projects.complaintManagementSystem.enums.AssignmentType;
import com.projects.complaintManagementSystem.enums.ComplaintCategoryType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EscalationLevel;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.mapper.ComplaintDomainMapper;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.messaging.RabbitEventPublisher;
import com.projects.complaintManagementSystem.messaging.dto.AuditEvent;
import com.projects.complaintManagementSystem.messaging.dto.ComplaintEvent;
import com.projects.complaintManagementSystem.messaging.dto.PushNotificationEvent;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.service.impl.ComplaintLifecycleServiceImpl;
import com.projects.complaintManagementSystem.service.impl.ComplaintStatusHistoryServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComplaintLifecycleAndMapperTest {

    @Mock private ComplaintRepository complaintRepository;
    @Mock private ComplaintAssignmentRepository complaintAssignmentRepository;
    @Mock private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock private UserService userService;
    @Mock private CloudService cloudService;
    @Mock private RabbitEventPublisher rabbitEventPublisher;

    @Spy private ComplaintSubResourceMapper subResourceMapper = new ComplaintSubResourceMapper();
    @Spy private ComplaintDomainMapper domainMapper = new ComplaintDomainMapper(subResourceMapper);

    @InjectMocks private ComplaintLifecycleServiceImpl lifecycleService;

    private ComplaintStatusHistoryServiceImpl statusHistoryService;

    private Department waterDept;
    private Department roadsDept;
    private User citizen;
    private User officer;
    private User otherOfficer;
    private User waterAdmin;
    private User roadsAdmin;
    private User superAdmin;
    private Complaint complaint;
    private ComplaintAssignment activeAssignment;

    @BeforeEach
    void setUp() {
        statusHistoryService = new ComplaintStatusHistoryServiceImpl(
                complaintStatusHistoryRepository,
                complaintRepository,
                complaintAssignmentRepository,
                userService,
                lifecycleService,
                subResourceMapper
        );

        waterDept = Department.builder().id(10L).name("Water").build();
        roadsDept = Department.builder().id(20L).name("Roads").build();

        citizen = buildUser(1L, "Asha", "Patil", RoleType.CITIZEN, null);
        officer = buildUser(2L, "Ravi", "Kulkarni", RoleType.OFFICER, waterDept);
        otherOfficer = buildUser(3L, "Meena", "Joshi", RoleType.OFFICER, waterDept);
        waterAdmin = buildUser(4L, "Suresh", "Deshmukh", RoleType.DEPARTMENT_ADMIN, waterDept);
        roadsAdmin = buildUser(5L, "Anita", "Rao", RoleType.DEPARTMENT_ADMIN, roadsDept);
        superAdmin = buildUser(6L, "Chief", "Admin", RoleType.SUPER_ADMIN, null);

        complaint = Complaint.builder()
                .id(101L)
                .complaintId("CMP-101")
                .title("Water pipeline leak")
                .description("Main valve leaking near school")
                .category(ComplaintCategoryType.WATER)
                .priority(PriorityType.HIGH)
                .status(ComplaintStatusType.IN_PROGRESS)
                .latitude(18.52)
                .longitude(73.85)
                .locationHint("Ward 4")
                .user(citizen)
                .department(waterDept)
                .complaintFiles(new ArrayList<>())
                .statusHistory(new ArrayList<>())
                .comments(new ArrayList<>())
                .assignments(new ArrayList<>())
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusHours(2))
                .build();

        activeAssignment = ComplaintAssignment.builder()
                .id(501L)
                .complaint(complaint)
                .officer(officer)
                .assignedBy(waterAdmin)
                .active(true)
                .assignmentType(AssignmentType.MANUAL)
                .assignmentStatus(AssignmentStatusType.ACCEPTED)
                .dueAt(LocalDateTime.now().plusHours(12))
                .assignedAt(LocalDateTime.now().minusHours(6))
                .build();
        complaint.getAssignments().add(activeAssignment);
    }

    @AfterEach
    void cleanupSync() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void transitionMatrixMatchesRoleAndStatusRules() {
        assertThat(lifecycleService.isTransitionAllowed(RoleType.CITIZEN, ComplaintStatusType.PENDING, ComplaintStatusType.IN_PROGRESS)).isFalse();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.OFFICER, ComplaintStatusType.PENDING, ComplaintStatusType.IN_PROGRESS)).isTrue();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.OFFICER, ComplaintStatusType.IN_PROGRESS, ComplaintStatusType.RESOLVED)).isTrue();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.OFFICER, ComplaintStatusType.IN_PROGRESS, ComplaintStatusType.REJECTED)).isTrue();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.OFFICER, ComplaintStatusType.IN_PROGRESS, ComplaintStatusType.PENDING)).isFalse();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.OFFICER, ComplaintStatusType.IN_PROGRESS, ComplaintStatusType.UNDER_REVIEW)).isFalse();

        assertThat(lifecycleService.isTransitionAllowed(RoleType.DEPARTMENT_ADMIN, ComplaintStatusType.UNDER_REVIEW, ComplaintStatusType.PENDING)).isTrue();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.DEPARTMENT_ADMIN, ComplaintStatusType.UNDER_REVIEW, ComplaintStatusType.IN_PROGRESS)).isTrue();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.DEPARTMENT_ADMIN, ComplaintStatusType.IN_PROGRESS, ComplaintStatusType.PENDING)).isFalse();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.SUPER_ADMIN, ComplaintStatusType.RESOLVED, ComplaintStatusType.IN_PROGRESS)).isFalse();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.SUPER_ADMIN, ComplaintStatusType.REJECTED, ComplaintStatusType.IN_PROGRESS)).isFalse();
        assertThat(lifecycleService.isTransitionAllowed(RoleType.SUPER_ADMIN, ComplaintStatusType.IN_PROGRESS, ComplaintStatusType.IN_PROGRESS)).isFalse();
    }

    @Test
    void deniedTransitionsAndScopeChecksThrowAppropriateExceptions() {
        when(complaintRepository.findByComplaintId("CMP-101")).thenReturn(Optional.of(complaint));

        when(userService.getCurrentUser()).thenReturn(citizen);
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.RESOLVED).build(),
                null
        )).isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(otherOfficer);
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L)).thenReturn(Optional.of(activeAssignment));
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.RESOLVED).build(),
                null
        )).isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(roadsAdmin);
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.RESOLVED).build(),
                null
        )).isInstanceOf(AccessDeniedException.class);

        when(userService.getCurrentUser()).thenReturn(officer);
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.PENDING).build(),
                null
        )).isInstanceOf(IllegalStateException.class);

        complaint.setStatus(ComplaintStatusType.REJECTED);
        when(userService.getCurrentUser()).thenReturn(superAdmin);
        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.IN_PROGRESS).build(),
                null
        )).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void resolvingComplaintClosesAssignmentAndEmitsHistoryAuditAndNotifications() {
        MockMultipartFile evidence = new MockMultipartFile("image", "proof.jpg", "image/jpeg", "img".getBytes());
        when(complaintRepository.findByComplaintId("CMP-101")).thenReturn(Optional.of(complaint));
        when(userService.getCurrentUser()).thenReturn(officer);
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L)).thenReturn(Optional.of(activeAssignment));
        when(cloudService.uploadFile(evidence)).thenReturn(new CloudUploadResult("https://cdn.example/proof.jpg", "proof_101", "image"));
        when(complaintStatusHistoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(complaintRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Complaint updated = lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder()
                        .status(ComplaintStatusType.RESOLVED)
                        .remarks("Valve replaced and tested")
                        .build(),
                evidence
        );

        assertThat(updated.getStatus()).isEqualTo(ComplaintStatusType.RESOLVED);
        assertThat(updated.getComplaintFiles()).hasSize(1);
        assertThat(activeAssignment.isActive()).isFalse();
        assertThat(activeAssignment.getAssignmentStatus()).isEqualTo(AssignmentStatusType.COMPLETED);
        assertThat(activeAssignment.getClosedAt()).isNotNull();

        verify(complaintStatusHistoryRepository).save(any(ComplaintStatusHistory.class));
        verify(rabbitEventPublisher, times(3)).publishAuditEvent(any(AuditEvent.class));
        verify(rabbitEventPublisher).publishComplaintEvent(any(ComplaintEvent.class));
        verify(rabbitEventPublisher, times(2)).publishNotificationJob(any(PushNotificationEvent.class));
    }

    @Test
    void statusHistoryEndpointFlowAlsoClosesAssignmentOnRejectedAndUsesLifecycleRules() {
        when(complaintRepository.findById(101L)).thenReturn(Optional.of(complaint));
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L)).thenReturn(Optional.of(activeAssignment));
        when(complaintStatusHistoryRepository.save(any())).thenAnswer(inv -> {
            ComplaintStatusHistory h = inv.getArgument(0);
            h.setId(77L);
            return h;
        });
        when(complaintRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(complaintStatusHistoryRepository.findByComplaintIdOrderByCreatedAtDesc(101L))
                .thenAnswer(inv -> complaint.getStatusHistory());

        ComplaintStatusHistoryResponse dto = statusHistoryService.addStatusHistory(
                ComplaintStatusHistoryRequestDto.builder()
                        .complaintId(101L)
                        .status(ComplaintStatusType.REJECTED)
                        .remarks("Duplicate invalid submission")
                        .build()
        );

        assertThat(dto.getStatus()).isEqualTo("REJECTED");
        assertThat(activeAssignment.isActive()).isFalse();
        assertThat(activeAssignment.getAssignmentStatus()).isEqualTo(AssignmentStatusType.REJECTED);
        verify(rabbitEventPublisher, atLeast(2)).publishAuditEvent(any(AuditEvent.class));
        verify(rabbitEventPublisher).publishNotificationJob(any(PushNotificationEvent.class));
    }

    @Test
    void rollbackCleansUploadedCloudFileAndDeleteDefersUntilCommit() {
        TransactionSynchronizationManager.initSynchronization();
        MockMultipartFile evidence = new MockMultipartFile("image", "evidence.png", "image/png", "png".getBytes());
        when(complaintRepository.findByComplaintId("CMP-101")).thenReturn(Optional.of(complaint));
        when(userService.getCurrentUser()).thenReturn(waterAdmin);
        when(complaintAssignmentRepository.findByComplaint_IdAndActiveTrue(101L)).thenReturn(Optional.of(activeAssignment));
        when(cloudService.uploadFile(evidence)).thenReturn(new CloudUploadResult("https://cdn.example/e.png", "orphan_101", "image"));
        when(complaintRepository.save(any())).thenThrow(new RuntimeException("Simulated DB flush error"));

        assertThatThrownBy(() -> lifecycleService.transitionStatus(
                "CMP-101",
                ComplaintStatusUpdateRequest.builder().status(ComplaintStatusType.RESOLVED).remarks("Done").build(),
                evidence
        )).isInstanceOf(RuntimeException.class);

        for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
            sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK);
        }
        verify(cloudService).deleteFile("orphan_101", "image");

        TransactionSynchronizationManager.clearSynchronization();
        TransactionSynchronizationManager.initSynchronization();
        ComplaintFile existingFile = ComplaintFile.builder().publicId("existing_99").resourceType("image").url("https://cdn/99").build();
        lifecycleService.deleteCloudFilesAfterCommit(List.of(existingFile));
        verify(cloudService, never()).deleteFile("existing_99", "image");

        for (TransactionSynchronization sync : TransactionSynchronizationManager.getSynchronizations()) {
            sync.afterCommit();
        }
        verify(cloudService).deleteFile("existing_99", "image");
    }

    @Test
    void mappersEnforceRoleBasedFieldVisibilityWithoutExposingEntities() {
        complaint.getComplaintFiles().add(ComplaintFile.builder()
                .publicId("file_1").url("https://cdn.example/1.jpg").resourceType("image").build());
        complaint.getStatusHistory().add(ComplaintStatusHistory.builder()
                .id(11L).complaint(complaint).status(ComplaintStatusType.IN_PROGRESS)
                .remarks("Assigned").updatedBy(waterAdmin).createdAt(LocalDateTime.now().minusHours(5)).build());
        complaint.getComments().add(ComplaintComment.builder()
                .id(21L).complaint(complaint).author(citizen).message("Public reply")
                .visibleToCitizen(true).createdAt(LocalDateTime.now().minusHours(4)).build());
        complaint.getComments().add(ComplaintComment.builder()
                .id(22L).complaint(complaint).author(waterAdmin).message("Internal fraud check note")
                .visibleToCitizen(false).createdAt(LocalDateTime.now().minusHours(3)).build());
        complaint.setEscalation(Escalation.builder()
                .id(31L).complaint(complaint).level(EscalationLevel.LEVEL_1)
                .escalatedTo(waterAdmin).reason("SLA risk").createdAt(LocalDateTime.now().minusHours(1)).build());
        complaint.setFeedback(Feedback.builder()
                .id(41L).complaint(complaint).user(citizen).rating(5).comment("Fast action").build());

        AIAnalysis analysis = AIAnalysis.builder()
                .id(61L)
                .complaint(complaint)
                .predictedCategory("WATER")
                .predictedPriority("HIGH")
                .sentimentScore(-0.6)
                .imageVerified(true)
                .confidenceScore(0.92)
                .fraudScore(85)
                .fraudLevel("HIGH_RISK")
                .build();

        ComplaintDetailResponseDto citizenDto = domainMapper.toDetailResponseForRole(
                complaint, RoleType.CITIZEN, activeAssignment, analysis);
        assertThat(citizenDto.getId()).isNull();
        assertThat(citizenDto.getAiAnalysis()).isNull();
        assertThat(citizenDto.getOfficerAi()).isNull();
        assertThat(citizenDto.getEscalation()).isNull();
        assertThat(citizenDto.getAssignments()).isNull();
        assertThat(citizenDto.getComments()).extracting("message").containsExactly("Public reply");
        assertThat(citizenDto.getTimeline()).hasSize(1);

        ComplaintDetailResponseDto officerDto = domainMapper.toDetailResponseForRole(
                complaint, RoleType.OFFICER, activeAssignment, analysis);
        assertThat(officerDto.getId()).isNull();
        assertThat(officerDto.getAiAnalysis()).isNull();
        assertThat(officerDto.getOfficerAi()).isNotNull();
        assertThat(officerDto.getOfficerAi().getPredictedCategory()).isEqualTo("WATER");
        assertThat(officerDto.getComments()).hasSize(2);

        ComplaintDetailResponseDto deptAdminDto = domainMapper.toDetailResponseForRole(
                complaint, RoleType.DEPARTMENT_ADMIN, activeAssignment, analysis);
        assertThat(deptAdminDto.getId()).isNull();
        assertThat(deptAdminDto.getAiAnalysis()).isNotNull();
        assertThat(deptAdminDto.getAiAnalysis().getFraudScore()).isEqualTo(85);
        assertThat(deptAdminDto.getEscalation().getLevel()).isEqualTo("LEVEL_1");

        ComplaintDetailResponseDto superAdminDto = domainMapper.toDetailResponseForRole(
                complaint, RoleType.SUPER_ADMIN, activeAssignment, analysis);
        assertThat(superAdminDto.getId()).isEqualTo(101L);
        assertThat(superAdminDto.getAiAnalysis().getFraudLevel()).isEqualTo("HIGH_RISK");

        ComplaintAttachmentMetadataDto attachmentMeta = subResourceMapper.toAttachmentMetadataDto(
                complaint.getComplaintFiles().get(0));
        assertThat(attachmentMeta.getPublicId()).isEqualTo("file_1");
    }

    private User buildUser(Long id, String firstName, String lastName, RoleType role, Department dept) {
        return User.builder()
                .id(id)
                .firstName(firstName)
                .lastName(lastName)
                .email("u" + id + "@example.test")
                .mobile("900000000" + id)
                .password("encoded")
                .role(role)
                .department(dept)
                .accountStatusType(AccountStatusType.ACTIVE)
                .build();
    }
}
