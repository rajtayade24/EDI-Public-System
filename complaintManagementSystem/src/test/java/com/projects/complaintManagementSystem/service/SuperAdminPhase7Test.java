package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.config.AppConfig;
import com.projects.complaintManagementSystem.dto.request.AccountStatusUpdateRequest;
import com.projects.complaintManagementSystem.dto.request.OfficerDepartmentTransferRequest;
import com.projects.complaintManagementSystem.dto.request.SlaPolicyCreateRequest;
import com.projects.complaintManagementSystem.dto.request.SlaPolicyUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.audit.AuditLogResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationMonitorItemDto;
import com.projects.complaintManagementSystem.dto.response.dashboard.CrossDepartmentAnalyticsResponseDto;
import com.projects.complaintManagementSystem.dto.response.department.SlaPolicyResponseDto;
import com.projects.complaintManagementSystem.dto.response.system.SystemHealthResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.OfficerResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserDto;
import com.projects.complaintManagementSystem.entity.AuditLog;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.Escalation;
import com.projects.complaintManagementSystem.entity.OfficerProfile;
import com.projects.complaintManagementSystem.entity.SlaPolicy;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.enums.EscalationLevel;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.repository.AIAnalysisRepository;
import com.projects.complaintManagementSystem.repository.AddressRepository;
import com.projects.complaintManagementSystem.repository.AuditLogRepository;
import com.projects.complaintManagementSystem.repository.ComplaintAssignmentRepository;
import com.projects.complaintManagementSystem.repository.ComplaintRepository;
import com.projects.complaintManagementSystem.repository.ComplaintStatusHistoryRepository;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.EscalationRepository;
import com.projects.complaintManagementSystem.repository.FeedbackRepository;
import com.projects.complaintManagementSystem.repository.SlaPolicyRepository;
import com.projects.complaintManagementSystem.repository.UserRepository;
import com.projects.complaintManagementSystem.security.AuthUtil;
import com.projects.complaintManagementSystem.service.impl.AuditLogServiceImpl;
import com.projects.complaintManagementSystem.service.impl.EscalationMonitorServiceImpl;
import com.projects.complaintManagementSystem.service.impl.SlaPolicyServiceImpl;
import com.projects.complaintManagementSystem.service.impl.SuperAdminDashboardServiceImpl;
import com.projects.complaintManagementSystem.service.impl.SystemHealthServiceImpl;
import com.projects.complaintManagementSystem.service.impl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SuperAdminPhase7Test {

    @Mock private UserRepository userRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private ComplaintAssignmentRepository complaintAssignmentRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private SlaPolicyRepository slaPolicyRepository;
    @Mock private EscalationRepository escalationRepository;
    @Mock private ComplaintRepository complaintRepository;
    @Mock private ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    @Mock private FeedbackRepository feedbackRepository;
    @Mock private AIAnalysisRepository aiAnalysisRepository;
    @Mock private AuditLogRepository auditLogRepository;
    @Mock private HttpServletRequest httpServletRequest;
    @Mock private UserService userService;
    @Mock private PythonAiService pythonAiService;
    @Mock private CloudService cloudService;
    @Mock private AuthUtil authUtil;
    @Mock private AppConfig appConfig;

    @Spy private ModelMapper modelMapper = new ModelMapper();
    @Spy private ComplaintSubResourceMapper subResourceMapper = new ComplaintSubResourceMapper();

    private UserServiceImpl userServiceImpl;
    private SlaPolicyServiceImpl slaPolicyService;
    private EscalationMonitorServiceImpl escalationMonitorService;
    private SuperAdminDashboardServiceImpl superAdminDashboardService;
    private AuditLogServiceImpl auditLogServiceImpl;

    private Department waterDept;
    private Department roadsDept;
    private User superAdmin;
    private User waterAdmin;
    private User roadsAdmin;
    private User waterOfficer;
    private User citizen;

    @BeforeEach
    void setUp() {
        userServiceImpl = new UserServiceImpl(
                userRepository, modelMapper, authUtil, appConfig,
                addressRepository, departmentRepository, complaintAssignmentRepository, auditLogService
        );
        slaPolicyService = new SlaPolicyServiceImpl(slaPolicyRepository, departmentRepository, userService, auditLogService);
        escalationMonitorService = new EscalationMonitorServiceImpl(escalationRepository, userService, subResourceMapper);
        superAdminDashboardService = new SuperAdminDashboardServiceImpl(
                userRepository, departmentRepository, complaintRepository, complaintAssignmentRepository,
                complaintStatusHistoryRepository, feedbackRepository, escalationRepository, aiAnalysisRepository, userService
        );
        auditLogServiceImpl = new AuditLogServiceImpl(auditLogRepository, httpServletRequest);

        waterDept = Department.builder().id(10L).name("Water").build();
        roadsDept = Department.builder().id(20L).name("Roads").build();

        superAdmin = buildUser(1L, "Chief", RoleType.SUPER_ADMIN, null, AccountStatusType.ACTIVE);
        waterAdmin = buildUser(2L, "WaterAdmin", RoleType.DEPARTMENT_ADMIN, waterDept, AccountStatusType.ACTIVE);
        roadsAdmin = buildUser(3L, "RoadsAdmin", RoleType.DEPARTMENT_ADMIN, roadsDept, AccountStatusType.ACTIVE);
        waterOfficer = buildUser(4L, "WaterOfficer", RoleType.OFFICER, waterDept, AccountStatusType.ACTIVE);
        waterOfficer.setOfficerProfile(OfficerProfile.builder().id(44L).employeeId("EMP-44").name("WaterOfficer").user(waterOfficer).build());
        citizen = buildUser(5L, "Citizen", RoleType.CITIZEN, null, AccountStatusType.ACTIVE);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void userAndOfficerStatusUpdatesAndTransferEnforceScopeActiveAssignmentsAndAudit() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(superAdmin, null, superAdmin.getAuthorities())
        );
        when(userRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        when(userRepository.findById(5L)).thenReturn(Optional.of(citizen));
        when(userRepository.findById(4L)).thenReturn(Optional.of(waterOfficer));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        // Cannot block self
        assertThatThrownBy(() -> userServiceImpl.updateUserAccountStatus(
                1L, AccountStatusUpdateRequest.builder().status(AccountStatusType.BLOCKED).reason("Test").build()
        )).isInstanceOf(IllegalStateException.class);

        UserDto blockedCitizen = userServiceImpl.updateUserAccountStatus(
                5L, AccountStatusUpdateRequest.builder().status(AccountStatusType.BLOCKED).reason("Abuse").build()
        );
        assertThat(blockedCitizen.getAccountStatusType()).isEqualTo(AccountStatusType.BLOCKED);
        verify(auditLogService).logAudit(superAdmin, ActionType.UPDATE, EntityNameType.USER, 5L, "ACTIVE", "BLOCKED", "Abuse");

        // Officer transfer fails while active assignments exist
        when(departmentRepository.findById(20L)).thenReturn(Optional.of(roadsDept));
        when(complaintAssignmentRepository.countByOfficer_IdAndActiveTrue(4L)).thenReturn(2L);
        assertThatThrownBy(() -> userServiceImpl.transferOfficerDepartment(
                4L, OfficerDepartmentTransferRequest.builder().targetDepartmentId(20L).reason("Reorg").build()
        )).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("active complaint assignments");

        // Succeeds when zero active assignments
        when(complaintAssignmentRepository.countByOfficer_IdAndActiveTrue(4L)).thenReturn(0L);
        OfficerResponseDto transferred = userServiceImpl.transferOfficerDepartment(
                4L, OfficerDepartmentTransferRequest.builder().targetDepartmentId(20L).reason("Reorg").build()
        );
        assertThat(transferred.getDepartmentName()).isEqualTo("Roads");
        verify(auditLogService).logAudit(superAdmin, ActionType.UPDATE, EntityNameType.USER, 4L, "Water", "Roads", "Reorg");

        // Department Admin limited to own department when updating officer status
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(waterAdmin, null, waterAdmin.getAuthorities())
        );
        when(userRepository.findById(2L)).thenReturn(Optional.of(waterAdmin));
        // waterOfficer now belongs to Roads after transfer above, so waterAdmin must be denied!
        assertThatThrownBy(() -> userServiceImpl.updateOfficerAccountStatus(
                4L, AccountStatusUpdateRequest.builder().status(AccountStatusType.BUSY).reason("Leave").build()
        )).isInstanceOf(AccessDeniedException.class);

        // RoadsAdmin (same department) succeeds
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(roadsAdmin, null, roadsAdmin.getAuthorities())
        );
        when(userRepository.findById(3L)).thenReturn(Optional.of(roadsAdmin));
        OfficerResponseDto updatedOfficer = userServiceImpl.updateOfficerAccountStatus(
                4L, AccountStatusUpdateRequest.builder().status(AccountStatusType.BUSY).reason("Training").build()
        );
        assertThat(updatedOfficer.getAccountStatus()).isEqualTo("BUSY");
    }

    @Test
    void slaPolicyCreateUpdateListAndEscalationMonitoringWorkCleanly() {
        when(userService.getCurrentUser()).thenReturn(superAdmin);
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(waterDept));
        when(slaPolicyRepository.existsByDepartment_IdAndPriority(10L, PriorityType.HIGH)).thenReturn(true);

        assertThatThrownBy(() -> slaPolicyService.createSlaPolicy(
                SlaPolicyCreateRequest.builder().departmentId(10L).priority(PriorityType.HIGH).dueHours(24).escalationHours(12).build()
        )).isInstanceOf(IllegalStateException.class);

        when(slaPolicyRepository.existsByDepartment_IdAndPriority(10L, PriorityType.MEDIUM)).thenReturn(false);
        when(slaPolicyRepository.save(any(SlaPolicy.class))).thenAnswer(inv -> {
            SlaPolicy p = inv.getArgument(0);
            p.setId(9L);
            return p;
        });
        SlaPolicyResponseDto created = slaPolicyService.createSlaPolicy(
                SlaPolicyCreateRequest.builder().departmentId(10L).priority(PriorityType.MEDIUM).dueHours(48).escalationHours(24).build()
        );
        assertThat(created.getId()).isEqualTo(9L);
        assertThat(created.getDepartment().getName()).isEqualTo("Water");

        SlaPolicy existingPolicy = SlaPolicy.builder()
                .id(9L).department(waterDept).priority(PriorityType.MEDIUM).dueHours(48).escalationHours(24).active(true).build();
        when(slaPolicyRepository.findById(9L)).thenReturn(Optional.of(existingPolicy));
        SlaPolicyResponseDto updated = slaPolicyService.updateSlaPolicy(
                9L, SlaPolicyUpdateRequest.builder().dueHours(36).escalationHours(18).active(false).build()
        );
        assertThat(updated.getDueHours()).isEqualTo(36);
        assertThat(updated.isActive()).isFalse();

        when(slaPolicyRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(existingPolicy), PageRequest.of(0, 20), 1));
        PagedResponse<SlaPolicyResponseDto> listed = slaPolicyService.getSlaPolicies(10L, null, null, 0, 20, "id", "asc");
        assertThat(listed.getContent()).hasSize(1);

        // Escalation monitoring
        Complaint comp = Complaint.builder().id(100L).complaintId("CMP-1").title("Leak").status(ComplaintStatusType.IN_PROGRESS)
                .priority(PriorityType.HIGH).department(waterDept).build();
        Escalation esc = Escalation.builder().id(5L).complaint(comp).level(EscalationLevel.LEVEL_2)
                .escalatedTo(superAdmin).reason("Overdue").build();
        when(escalationRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(esc), PageRequest.of(0, 20), 1));

        PagedResponse<EscalationMonitorItemDto> escPage = escalationMonitorService.getEscalations(
                EscalationLevel.LEVEL_2, 10L, null, null, "CMP-1", null, null, 0, 20, "createdAt", "desc"
        );
        assertThat(escPage.getContent()).hasSize(1);
        assertThat(escPage.getContent().get(0).getComplaintId()).isEqualTo("CMP-1");
    }

    @Test
    void crossDepartmentAnalyticsAuditExportAndSanitizedHealthWorkCorrectly() throws Exception {
        when(userService.getCurrentUser()).thenReturn(superAdmin);

        Complaint c1 = Complaint.builder().id(1L).complaintId("CMP-1").department(waterDept)
                .status(ComplaintStatusType.RESOLVED).createdAt(LocalDateTime.now().minusDays(2)).build();
        when(departmentRepository.findAll()).thenReturn(List.of(waterDept, roadsDept));
        when(complaintRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(c1));
        when(complaintAssignmentRepository.findAllByOrderByAssignedAtDesc()).thenReturn(List.of());
        when(complaintStatusHistoryRepository.findAll()).thenReturn(List.of());
        when(feedbackRepository.findAll()).thenReturn(List.of());
        when(escalationRepository.findAll()).thenReturn(List.of());
        when(userRepository.countByRoleAndDepartment_IdAndAccountStatusType(any(), any(), any())).thenReturn(2L);

        CrossDepartmentAnalyticsResponseDto analytics = superAdminDashboardService.getCrossDepartmentAnalytics(null, null);
        assertThat(analytics.getTotalDepartments()).isEqualTo(2);
        assertThat(analytics.getTotalComplaints()).isEqualTo(1);
        assertThat(analytics.getOverallResolutionRatePercent()).isEqualTo(100.0);

        // Audit entityId bugfix + formula-safe CSV export + date range bound check
        when(auditLogRepository.save(any(AuditLog.class))).thenAnswer(inv -> inv.getArgument(0));
        auditLogServiceImpl.logAudit(superAdmin, ActionType.UPDATE, EntityNameType.USER, 55L, "A", "B", "Updated");
        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getEntityId()).isEqualTo(55L);

        LocalDateTime now = LocalDateTime.now();
        assertThatThrownBy(() -> auditLogServiceImpl.exportLogsCsv(
                null, null, null, null, now.minusDays(120), now
        )).isInstanceOf(BadRequestException.class)
                .hasMessageContaining("90 days");

        AuditLog csvRow = AuditLog.builder()
                .id(7L).actor(superAdmin).actionType(ActionType.UPDATE).entityName(EntityNameType.USER)
                .entityId(55L).oldValue("ACTIVE").newValue("BLOCKED").remarks("=cmd('calc')")
                .ipAddress("10.0.0.1").userAgent("SecretAgent").createdAt(now).build();
        when(auditLogRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(csvRow)));

        String csv = auditLogServiceImpl.exportLogsCsv(null, null, null, null, now.minusDays(7), now);
        assertThat(csv).contains("\"'=cmd('calc')\"");
        assertThat(csv).doesNotContain("10.0.0.1");
        assertThat(csv).doesNotContain("SecretAgent");

        // System health reports UP / DEGRADED without leaking URLs or passwords
        DataSource ds = mock(DataSource.class);
        Connection conn = mock(Connection.class);
        when(ds.getConnection()).thenReturn(conn);
        when(conn.isValid(2)).thenReturn(true);

        RedisConnectionFactory redisFactory = mock(RedisConnectionFactory.class);
        RedisConnection redisConn = mock(RedisConnection.class);
        when(redisFactory.getConnection()).thenReturn(redisConn);
        when(redisConn.ping()).thenReturn("PONG");
        when(pythonAiService.checkHealth()).thenReturn(false);

        SystemHealthServiceImpl healthService = new SystemHealthServiceImpl(
                userService,
                providerOf(ds),
                providerOf(redisFactory),
                providerOf(pythonAiService),
                providerOf(cloudService)
        );
        SystemHealthResponseDto health = healthService.getSystemHealth();
        assertThat(health.getOverallStatus()).isEqualTo("DEGRADED");
        assertThat(health.getDependencies().get("database").getStatus()).isEqualTo("UP");
        assertThat(health.getDependencies().get("redis").getStatus()).isEqualTo("UP");
        assertThat(health.getDependencies().get("pythonAi").getStatus()).isEqualTo("DOWN");
        assertThat(health.getDependencies().get("storage").getStatus()).isEqualTo("UP");
        assertThat(health.getDependencies().get("database").getDetail()).doesNotContain("jdbc:", "localhost");
    }

    private <T> ObjectProvider<T> providerOf(T instance) {
        @SuppressWarnings("unchecked")
        ObjectProvider<T> provider = mock(ObjectProvider.class);
        when(provider.getIfAvailable()).thenReturn(instance);
        return provider;
    }

    private User buildUser(Long id, String name, RoleType role, Department dept, AccountStatusType status) {
        return User.builder()
                .id(id)
                .firstName(name)
                .lastName("User")
                .email(name.toLowerCase() + "@example.test")
                .mobile("90000000" + id)
                .password("enc")
                .role(role)
                .department(dept)
                .accountStatusType(status)
                .build();
    }
}
