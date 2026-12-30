package com.projects.complaintManagementSystem.dto.response.common;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSummaryResponseDto {
    private Long id;
    private String name;
    private String email;
    private String mobile;
    private String role;
}
