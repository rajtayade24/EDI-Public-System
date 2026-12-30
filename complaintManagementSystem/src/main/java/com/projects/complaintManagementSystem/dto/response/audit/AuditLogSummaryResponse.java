package com.projects.complaintManagementSystem.dto.response.audit;

import com.projects.complaintManagementSystem.dto.response.dashboard.NameCountDto;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogSummaryResponse {
    private Long totalLogs;
    private LocalDateTime from;
    private LocalDateTime to;
    private LocalDateTime lastLogAt;

    private List<NameCountDto> logsByAction;
    private List<NameCountDto> logsByEntity;
    private List<NameCountDto> logsByActor;
}