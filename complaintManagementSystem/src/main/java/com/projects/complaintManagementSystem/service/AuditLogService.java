package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.audit.AuditLogResponseDto;
import com.projects.complaintManagementSystem.dto.response.audit.AuditLogSummaryResponse;
import com.projects.complaintManagementSystem.entity.User;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface AuditLogService {

//     AuditLogResponseDto logAction(
    AuditLogResponseDto logAudit(
            User actor,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            String oldValue,
            String newValue,
            String remarks,
            String ipAddress,
            String userAgent
    );

     void logAudit(
            User actor,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            Object oldValue,
            Object newValue,
            String remarks
    );

    Page<AuditLogResponseDto> getLogs(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );

    AuditLogResponseDto getById(Long id);

    AuditLogSummaryResponse getSummary(LocalDateTime from, LocalDateTime to);

    java.util.List<AuditLogResponseDto> getLogsForExport(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to
    );

    String exportLogsCsv(
            Long actorId,
            ActionType actionType,
            EntityNameType entityName,
            Long entityId,
            LocalDateTime from,
            LocalDateTime to
    );
}