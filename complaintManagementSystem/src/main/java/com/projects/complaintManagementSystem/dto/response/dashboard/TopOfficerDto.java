package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopOfficerDto {
    private Long officerId;
    private String officerName;
    private String departmentName;
    private Long activeAssignments;
    private Long completedAssignments;
    private Long overdueAssignments;
}