package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerWorkloadDto {
    private Long officerId;
    private String officerName;
    private Long activeAssignments;
    private Long completedAssignments;
    private Long overdueAssignments;
}