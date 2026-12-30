package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EscalationMonitorItemDto {

    private Long id;
    private String complaintId;
    private String complaintTitle;
    private String complaintStatus;
    private String complaintPriority;
    private DepartmentSummaryResponseDto department;
    private String level;
    private UserPublicResponseDto escalatedTo;
    private String reason;
    private LocalDateTime createdAt;
}
