package com.projects.complaintManagementSystem.dto.response.user;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerResponseDto {
    private Long id;

    private String name;
    private String employeeId;
    private String officialEmail;
    private String officeMobile;
    private String designation;
    private String officeAddress;
    private String accessScope;
    private LocalDateTime joiningDate;
    private LocalDateTime lastLoginAt;

    private String  accountStatus;
    private String  departmentName;
}
