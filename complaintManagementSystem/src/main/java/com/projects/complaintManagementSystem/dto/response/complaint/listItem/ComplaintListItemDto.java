package com.projects.complaintManagementSystem.dto.response.complaint.listItem;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintListItemDto {
    private String complaintId;
    private String title;
    private String status;
    private String priority;
    private String category;
    private String department;
    String locationHint;
    UserPublicResponseDto user;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}