package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopDepartmentDto {
    private Long departmentId;
    private String departmentName;
    private Long complaintCount;
    private Long activeComplaints;
    private Long resolvedComplaints;
}