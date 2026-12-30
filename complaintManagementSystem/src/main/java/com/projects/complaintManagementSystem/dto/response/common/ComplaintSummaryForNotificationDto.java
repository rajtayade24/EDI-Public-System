package com.projects.complaintManagementSystem.dto.response.common;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintSummaryForNotificationDto {
    private Long id;
    private String complaintId;
    private String title;
    private String status;
}
