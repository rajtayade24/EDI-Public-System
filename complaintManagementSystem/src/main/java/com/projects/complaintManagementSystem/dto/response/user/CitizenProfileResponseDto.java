package com.projects.complaintManagementSystem.dto.response.user;

import com.projects.complaintManagementSystem.dto.response.address.AddressDto;
import com.projects.complaintManagementSystem.enums.AccountStatusType;
import com.projects.complaintManagementSystem.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Citizen-safe profile DTO exposing only personal account properties without staff/internal attributes.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitizenProfileResponseDto {

    private Long id;
    private String email;
    private String mobile;
    private String firstName;
    private String middleName;
    private String lastName;
    private RoleType role;
    private AccountStatusType accountStatusType;
    private boolean emailVerified;
    private boolean mobileVerified;
    private List<AddressDto> addresses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
