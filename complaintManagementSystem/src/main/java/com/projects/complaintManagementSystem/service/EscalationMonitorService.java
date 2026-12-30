package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.common.PagedResponse;
import com.projects.complaintManagementSystem.dto.response.complaint.EscalationMonitorItemDto;
import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.EscalationLevel;

import java.time.LocalDateTime;

public interface EscalationMonitorService {

    PagedResponse<EscalationMonitorItemDto> getEscalations(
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
    );
}
