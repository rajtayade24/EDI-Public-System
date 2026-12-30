package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.request.SlaPolicyCreateRequest;
import com.projects.complaintManagementSystem.dto.request.SlaPolicyUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.department.SlaPolicyResponseDto;
import com.projects.complaintManagementSystem.entity.Department;
import com.projects.complaintManagementSystem.entity.SlaPolicy;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.exceptions.ResourceNotFoundException;
import com.projects.complaintManagementSystem.repository.DepartmentRepository;
import com.projects.complaintManagementSystem.repository.SlaPolicyRepository;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.SlaPolicyService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SlaPolicyServiceImpl implements SlaPolicyService {

    private final SlaPolicyRepository slaPolicyRepository;
    private final DepartmentRepository departmentRepository;
    private final UserService userService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<SlaPolicyResponseDto> getSlaPolicies(
            Long departmentId,
            PriorityType priority,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        requireSuperAdmin();

        Specification<SlaPolicy> spec = (root, query, cb) -> cb.conjunction();
        if (departmentId != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("department").get("id"), departmentId));
        }
        if (priority != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
        }
        if (active != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("active"), active));
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.SLA_POLICY_SORT_FIELDS, "id"
        );
        Page<SlaPolicyResponseDto> mapped = slaPolicyRepository.findAll(spec, pageable).map(this::toDto);
        return PagedResponse.from(mapped);
    }

    @Override
    @Transactional
    public SlaPolicyResponseDto createSlaPolicy(SlaPolicyCreateRequest request) {
        User currentUser = requireSuperAdmin();
        if (request == null || request.getDepartmentId() == null || request.getPriority() == null) {
            throw new BadRequestException("departmentId, priority, dueHours, and escalationHours are required");
        }

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        if (slaPolicyRepository.existsByDepartment_IdAndPriority(department.getId(), request.getPriority())) {
            throw new IllegalStateException(
                    "SLA policy already exists for department " + department.getName() + " and priority " + request.getPriority()
            );
        }

        SlaPolicy policy = SlaPolicy.builder()
                .department(department)
                .priority(request.getPriority())
                .dueHours(request.getDueHours())
                .escalationHours(request.getEscalationHours())
                .active(request.isActive())
                .build();

        SlaPolicy saved = slaPolicyRepository.save(policy);
        auditLogService.logAudit(
                currentUser,
                ActionType.CREATE,
                EntityNameType.DEPARTMENT,
                department.getId(),
                null,
                "priority=" + saved.getPriority() + ",dueHours=" + saved.getDueHours() + ",escalationHours=" + saved.getEscalationHours(),
                "SLA policy created"
        );
        return toDto(saved);
    }

    @Override
    @Transactional
    public SlaPolicyResponseDto updateSlaPolicy(Long id, SlaPolicyUpdateRequest request) {
        User currentUser = requireSuperAdmin();
        if (request == null) {
            throw new BadRequestException("SLA policy update payload is required");
        }

        SlaPolicy policy = slaPolicyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SLA policy not found"));

        String oldState = "dueHours=" + policy.getDueHours()
                + ",escalationHours=" + policy.getEscalationHours()
                + ",active=" + policy.isActive();

        policy.setDueHours(request.getDueHours());
        policy.setEscalationHours(request.getEscalationHours());
        policy.setActive(Boolean.TRUE.equals(request.getActive()));

        SlaPolicy saved = slaPolicyRepository.save(policy);

        String newState = "dueHours=" + saved.getDueHours()
                + ",escalationHours=" + saved.getEscalationHours()
                + ",active=" + saved.isActive();

        Long deptId = saved.getDepartment() != null ? saved.getDepartment().getId() : saved.getId();
        auditLogService.logAudit(
                currentUser,
                ActionType.UPDATE,
                EntityNameType.DEPARTMENT,
                deptId,
                oldState,
                newState,
                "SLA policy updated (policyId=" + saved.getId() + ")"
        );
        return toDto(saved);
    }

    private User requireSuperAdmin() {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can manage SLA policies");
        }
        return currentUser;
    }

    private SlaPolicyResponseDto toDto(SlaPolicy policy) {
        Department dept = policy.getDepartment();
        DepartmentSummaryResponseDto deptSummary = dept == null
                ? null
                : DepartmentSummaryResponseDto.builder()
                .id(dept.getId())
                .name(dept.getName())
                .build();

        return SlaPolicyResponseDto.builder()
                .id(policy.getId())
                .department(deptSummary)
                .priority(policy.getPriority())
                .dueHours(policy.getDueHours())
                .escalationHours(policy.getEscalationHours())
                .active(policy.isActive())
                .createdAt(policy.getCreatedAt())
                .updatedAt(policy.getUpdatedAt())
                .build();
    }
}
