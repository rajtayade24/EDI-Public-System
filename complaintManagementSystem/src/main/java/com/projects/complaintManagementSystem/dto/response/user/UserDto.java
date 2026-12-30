package com.projects.complaintManagementSystem.dto.response.user;

import com.projects.complaintManagementSystem.dto.response.address.AddressDto;
import com.projects.complaintManagementSystem.dto.response.common.DepartmentSummaryResponseDto;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;

    private String email;
    private String mobile;

    private String firstName;
    private String middleName;
    private String lastName;

    private RoleType role;
    private AccountStatusType accountStatusType;
    boolean emailVerified;
    boolean mobileVerified;

    private List<AddressDto> addresses = new ArrayList<>();

    DepartmentSummaryResponseDto department;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}