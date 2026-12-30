package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NameCountDto {
    private String name;
    private Long count;
}