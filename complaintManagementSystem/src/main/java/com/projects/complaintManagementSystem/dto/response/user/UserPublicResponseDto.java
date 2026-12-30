package com.projects.complaintManagementSystem.dto.response.user;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPublicResponseDto {
    private Long id;
    private String name;
    private String rol;
}
