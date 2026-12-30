package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationMonitorItemDto;
import com.projects.complaintManagementSystem.entity.Complaint;
import com.projects.complaintManagementSystem.entity.Escalation;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EscalationLevel;
import com.projects.complaintManagementSystem.enums.RoleType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.mapper.ComplaintSubResourceMapper;
import com.projects.complaintManagementSystem.repository.EscalationRepository;
import com.projects.complaintManagementSystem.service.EscalationMonitorService;
import com.projects.complaintManagementSystem.service.UserService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EscalationMonitorServiceImpl implements EscalationMonitorService {

    private final EscalationRepository escalationRepository;
    private final UserService userService;
    private final ComplaintSubResourceMapper subResourceMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EscalationMonitorItemDto> getEscalations(
            EscalationLevel level,
            Long departmentId,
            ComplaintStatusType complaintStatus,
            Long escalatedToUserId,
            String search,
            LocalDateTime from,
            LocalDateTime to,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        User currentUser = userService.getCurrentUser();
        if (currentUser.getRole() != RoleType.SUPER_ADMIN) {
            throw new AccessDeniedException("Only super admin can monitor cross-department escalations");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("'from' date-time must not be after 'to'");
        }

        Specification<Escalation> spec = (root, query, cb) -> cb.conjunction();

        if (level != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("level"), level));
        }
        if (departmentId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.join("complaint").get("department").get("id"), departmentId));
        }
        if (complaintStatus != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.join("complaint").get("status"), complaintStatus));
        }
        if (escalatedToUserId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("escalatedTo").get("id"), escalatedToUserId));
        }
        if (search != null && !search.isBlank()) {
            String like = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            spec = spec.and((root, query, cb) -> {
                var complaint = root.join("complaint");
                return cb.or(
                        cb.like(cb.lower(complaint.get("complaintId")), like),
                        cb.like(cb.lower(complaint.get("title")), like),
                        cb.like(cb.lower(root.get("reason")), like)
                );
            });
        }
        if (from != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), to));
        }

        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, sortDir, PageableSupport.ESCALATION_SORT_FIELDS, "createdAt"
        );
        Page<EscalationMonitorItemDto> mapped = escalationRepository.findAll(spec, pageable).map(this::toDto);
        return PagedResponse.from(mapped);
    }

    private EscalationMonitorItemDto toDto(Escalation escalation) {
        Complaint c = escalation.getComplaint();
        return EscalationMonitorItemDto.builder()
                .id(escalation.getId())
                .complaintId(c != null ? c.getComplaintId() : null)
                .complaintTitle(c != null ? c.getTitle() : null)
                .complaintStatus(c != null && c.getStatus() != null ? c.getStatus().name() : null)
                .complaintPriority(c != null && c.getPriority() != null ? c.getPriority().name() : null)
                .department(c != null ? subResourceMapper.toDepartmentSummary(c.getDepartment()) : null)
                .level(escalation.getLevel() != null ? escalation.getLevel().name() : null)
                .escalatedTo(subResourceMapper.toUserPublicSummary(escalation.getEscalatedTo()))
                .reason(escalation.getReason())
                .createdAt(escalation.getCreatedAt())
                .build();
    }
}
