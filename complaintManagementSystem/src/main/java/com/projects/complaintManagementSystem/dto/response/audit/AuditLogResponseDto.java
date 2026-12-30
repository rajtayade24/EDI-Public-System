package com.projects.complaintManagementSystem.dto.response.audit;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import lombok.*;

import java.time.LocalDateTime;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponseDto {
    private Long id;
    private UserPublicResponseDto actor;
    private ActionType actionType;
    private EntityNameType entityName;
    private Long entityId;
    private String oldValue;
    private String newValue;
    private String remarks;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
}