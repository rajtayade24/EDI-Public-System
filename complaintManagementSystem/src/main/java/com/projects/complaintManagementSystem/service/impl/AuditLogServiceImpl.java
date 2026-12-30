package com.projects.complaintManagementSystem.service.impl;

import com.projects.complaintManagementSystem.dto.response.audit.AuditLogResponseDto;
import com.projects.complaintManagementSystem.dto.response.audit.AuditLogSummaryResponse;
import com.projects.complaintManagementSystem.dto.response.dashboard.NameCountDto;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import com.projects.complaintManagementSystem.entity.AuditLog;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.repository.AuditLogRepository;
import com.projects.complaintManagementSystem.service.AuditLogService;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private static final int MAX_EXPORT_ROWS = 5000;
    private static final long MAX_EXPORT_DAYS = 90L;

    private final AuditLogRepository auditLogRepository;
    private final HttpServletRequest httpServletRequest;

    @Override
    @Transactional(
            propagation = Propagation.REQUIRES_NEW
    )
    public AuditLogResponseDto logAudit(
            User actor,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            String oldValue,
            String newValue,
            String remarks,
            String ipAddress,
            String userAgent
    ) {
        AuditLog entry = AuditLog.builder()
                .actor(actor)
                .actionType(actionType)
                .entityName(entityName)
                .entityId(entityId != null ? entityId : 0L)
                .oldValue(oldValue)
                .newValue(newValue)
                .remarks(remarks)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();

        return toDto(auditLogRepository.save(entry));
    }

    public void logAudit(
            User actor,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            Object oldValue,
            Object newValue,
            String remarks
    ) {
        String ipAddress = null;
        String userAgent = null;
        try {
            if (httpServletRequest != null) {
                ipAddress = httpServletRequest.getRemoteAddr();
                userAgent = httpServletRequest.getHeader("User-Agent");
            }
        } catch (RuntimeException ignored) {
            // Outside an HTTP request context (e.g., async or unit test)
        }

        logAudit(
                actor,
                actionType,
                entityName,
                entityId,
                oldValue != null ? oldValue.toString() : null,
                newValue != null ? newValue.toString() : null,
                remarks,
                ipAddress,
                userAgent
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponseDto> getLogs(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    ) {
        Specification<AuditLog> spec = buildSpecification(actorId, actionType, entityName, entityId, from, to);
        return auditLogRepository.findAll(spec, pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogResponseDto getById(Long id) {
        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Audit log not found with id: " + id));
        return toDto(auditLog);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLogSummaryResponse getSummary(LocalDateTime from, LocalDateTime to) {
        Specification<AuditLog> spec = buildSpecification(null, null, null, null, from, to);
        List<AuditLog> logs = auditLogRepository.findAll(spec);

        List<NameCountDto> byAction = groupBy(logs, log -> safe(log.getActionType()));
        List<NameCountDto> byEntity = groupBy(logs, log -> safe(log.getEntityName()));
        List<NameCountDto> byActor = groupBy(logs, log -> {
            if (log.getActor() == null) return "SYSTEM";
            String name = (log.getActor().getFirstName() + " " + log.getActor().getLastName()).trim();
            return name.isBlank() ? "SYSTEM" : name;
        });

        LocalDateTime lastLogAt = logs.stream()
                .map(AuditLog::getCreatedAt)
                .filter(Objects::nonNull)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        return AuditLogSummaryResponse.builder()
                .totalLogs((long) logs.size())
                .from(from)
                .to(to)
                .lastLogAt(lastLogAt)
                .logsByAction(byAction)
                .logsByEntity(byEntity)
                .logsByActor(byActor)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogResponseDto> getLogsForExport(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to
    ) {
        validateExportWindow(from, to);
        Specification<AuditLog> spec = buildSpecification(actorId, actionType, entityName, entityId, from, to);
        PageRequest limitPage = PageRequest.of(0, MAX_EXPORT_ROWS, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<AuditLogResponseDto> rows = auditLogRepository.findAll(spec, limitPage).getContent()
                .stream()
                .map(this::toExportSafeDto)
                .toList();
        log.info("Audit logs export generated rows={} from={} to={}", rows.size(), from, to);
        return rows;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportLogsCsv(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to
    ) {
        List<AuditLogResponseDto> rows = getLogsForExport(actorId, actionType, entityName, entityId, from, to);
        StringBuilder csv = new StringBuilder();
        csv.append("id,createdAt,actorId,actorName,actionType,entityName,entityId,oldValue,newValue,remarks\n");
        for (AuditLogResponseDto row : rows) {
            csv.append(csvCell(row.getId())).append(',')
                    .append(csvCell(row.getCreatedAt())).append(',')
                    .append(csvCell(row.getActor() != null ? row.getActor().getId() : null)).append(',')
                    .append(csvCell(row.getActor() != null ? row.getActor().getName() : "SYSTEM")).append(',')
                    .append(csvCell(row.getActionType())).append(',')
                    .append(csvCell(row.getEntityName())).append(',')
                    .append(csvCell(row.getEntityId())).append(',')
                    .append(csvCell(row.getOldValue())).append(',')
                    .append(csvCell(row.getNewValue())).append(',')
                    .append(csvCell(row.getRemarks()))
                    .append('\n');
        }
        return csv.toString();
    }

    private void validateExportWindow(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            throw new BadRequestException("Both 'from' and 'to' date-time parameters are required for audit log export");
        }
        if (from.isAfter(to)) {
            throw new BadRequestException("'from' date-time must not be after 'to'");
        }
        if (Duration.between(from, to).toDays() > MAX_EXPORT_DAYS) {
            throw new BadRequestException("Audit log export date range cannot exceed " + MAX_EXPORT_DAYS + " days");
        }
    }

    private AuditLogResponseDto toExportSafeDto(AuditLog logEntry) {
        AuditLogResponseDto dto = toDto(logEntry);
        dto.setIpAddress(null);
        dto.setUserAgent(null);
        return dto;
    }

    private String csvCell(Object raw) {
        if (raw == null) {
            return "\"\"";
        }
        String text = raw.toString().replace("\r", " ").replace("\n", " ");
        if (!text.isEmpty()) {
            char first = text.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                text = "'" + text;
            }
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private Specification<AuditLog> buildSpecification(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to
    ) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (actorId != null) {
                predicates.add(
                        cb.equal(
                                root.join("actor", JoinType.LEFT).get("id"),
                                actorId
                        )
                );
            }

            if (actionType != null) {
                predicates.add(
                        cb.equal(
                                root.get("actionType"),
                                actionType
                        )
                );
            }

            if (entityName != null) {
                predicates.add(
                        cb.equal(
                                root.get("entityName"),
                                entityName
                        )
                );
            }

            if (entityId != null) {
                predicates.add(
                        cb.equal(
                                root.get("entityId"),
                                entityId
                        )
                );
            }

            if (from != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("createdAt"),
                                from
                        )
                );
            }

            if (to != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("createdAt"),
                                to
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private AuditLogResponseDto toDto(AuditLog log) {

        UserPublicResponseDto actor = null;

        if (log.getActor() != null) {
            actor = UserPublicResponseDto.builder()
                    .id(log.getActor().getId())
                    .name(
                            (log.getActor().getFirstName() == null ? "" : log.getActor().getFirstName())
                                    + " "
                                    + (log.getActor().getLastName() == null ? "" : log.getActor().getLastName())
                    )
                    .build();
        }

        return AuditLogResponseDto.builder()
                .id(log.getId())
                .actor(actor)
                .actionType(log.getActionType())
                .entityName(log.getEntityName())
                .entityId(log.getEntityId())
                .oldValue(log.getOldValue())
                .newValue(log.getNewValue())
                .remarks(log.getRemarks())
                .ipAddress(log.getIpAddress())
                .userAgent(log.getUserAgent())
                .createdAt(log.getCreatedAt())
                .build();
    }

    private List<NameCountDto> groupBy(List<AuditLog> logs, Function<AuditLog, String> extractor) {
        Map<String, Long> map = logs.stream()
                .collect(Collectors.groupingBy(
                        log -> {
                            String v = extractor.apply(log);
                            return (v == null || v.isBlank()) ? "UNKNOWN" : v;
                        },
                        Collectors.counting()
                ));

        return map.entrySet().stream()
                .map(e -> NameCountDto.builder().name(e.getKey()).count(e.getValue()).build())
                .toList();
    }

    private String safe(Enum<?> value) {
        return value == null
                ? "UNKNOWN"
                : value.name();
    }
}