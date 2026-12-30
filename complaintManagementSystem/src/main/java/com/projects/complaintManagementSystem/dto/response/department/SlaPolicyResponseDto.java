package com.projects.complaintManagementSystem.dto.response.department;

import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.enums.PriorityType;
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
public class SlaPolicyResponseDto {

    private Long id;
    private DepartmentSummaryResponseDto department;
    private PriorityType priority;
    private Integer dueHours;
    private Integer escalationHours;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
