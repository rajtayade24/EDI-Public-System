package com.projects.complaintManagementSystem.messaging.dto;

import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {

    private Long actorId;
    private ActionType actionType;
    private EntityNameType entityName;
    private Long entityId;

    private Object oldValue;
    private Object newValue;

    private String remarks;
    private String ipAddress;
    private String userAgent;

    private LocalDateTime timestamp;
}