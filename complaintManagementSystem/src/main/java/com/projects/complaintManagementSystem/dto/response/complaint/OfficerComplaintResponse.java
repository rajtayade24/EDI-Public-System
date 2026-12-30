package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerComplaintResponse {

    private String complaintId;
    private String title;
    private String description;
    private String ocrText;

    private String category;
    private String priority;
    private String status;
    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private String locationHint;

    private UserPublicResponseDto citizen;

    private String departmentName;

    private boolean overdue;

    private OfficerAIResponse aiResponse;
    private ComplaintStatusHistoryResponse statusHistory;

    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime updatedAt;
    private LocalDateTime dueAt;
}