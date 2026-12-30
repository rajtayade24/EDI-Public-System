package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerAssignedComplaintDto {
    private String complaintId;
    private String title;
    private String status;
    private String priority;
    private String category;
    private String department;
    private String assignmentStatus;
    private String assignmentType;
    private Double matchScore;
}