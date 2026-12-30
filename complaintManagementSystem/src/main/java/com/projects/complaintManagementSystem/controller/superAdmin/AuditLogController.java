package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.dto.response.audit.AuditLogResponseDto;
import com.projects.complaintManagementSystem.dto.response.audit.AuditLogSummaryResponse;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.exceptions.BadRequestException;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.util.PageableSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/super-admin/logs")
@RequiredArgsConstructor
@Tag(name = "Super Admin", description = "Immutable audit trail query, summary, and CSV export")
@SecurityRequirement(name = "bearerAuth")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @Operation(summary = "Query audit logs (paginated)", description = "Role: SUPER_ADMIN.")
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Page<AuditLogResponseDto>> getLogs(
            @RequestParam(required = false) Long actorId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String entityName,
            @RequestParam(required = false) Long entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        ActionType actionTypeEnum = null;
        if (actionType != null && !actionType.isBlank()) {
            actionTypeEnum = ActionType.valueOf(actionType);
        }

        EntityNameType entityNameEnum = null;
        if (entityName != null && !entityName.isBlank()) {
            entityNameEnum = EntityNameType.valueOf(entityName);
        }
        
        Pageable pageable = PageableSupport.createPageable(
                page, size, sortBy, direction, PageableSupport.AUDIT_LOG_SORT_FIELDS, "createdAt"
        );

        return ResponseEntity.ok(
                auditLogService.getLogs(
                        actorId,
                        actionTypeEnum,
                        entityNameEnum,
                        entityId,
                        from,
                        to,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AuditLogResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(auditLogService.getById(id));
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<AuditLogSummaryResponse> getSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(auditLogService.getSummary(from, to));
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<?> exportLogs(
            @RequestParam(required = false) Long actorId,
            @RequestParam(required = false) String actionType,
            @RequestParam(required = false) String entityName,
            @RequestParam(required = false) Long entityId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @RequestParam(defaultValue = "CSV") String format
    ) {
        ActionType actionTypeEnum = parseActionType(actionType);
        EntityNameType entityNameEnum = parseEntityName(entityName);

        String normalizedFormat = format == null ? "CSV" : format.trim().toUpperCase(java.util.Locale.ROOT);
        if ("JSON".equals(normalizedFormat)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(auditLogService.getLogsForExport(actorId, actionTypeEnum, entityNameEnum, entityId, from, to));
        }
        if (!"CSV".equals(normalizedFormat)) {
            throw new BadRequestException("Unsupported export format; allowed formats: CSV, JSON");
        }

        String csv = auditLogService.exportLogsCsv(actorId, actionTypeEnum, entityNameEnum, entityId, from, to);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename("audit-logs.csv").build());
        return ResponseEntity.ok()
                .headers(headers)
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private ActionType parseActionType(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return ActionType.valueOf(raw.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid actionType: " + raw);
        }
    }

    private EntityNameType parseEntityName(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return EntityNameType.valueOf(raw.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid entityName: " + raw);
        }
    }
}