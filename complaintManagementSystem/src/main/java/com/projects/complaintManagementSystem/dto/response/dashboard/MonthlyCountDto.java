package com.projects.complaintManagementSystem.dto.response.dashboard;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyCountDto {
    private String month;
    private Long count;
}