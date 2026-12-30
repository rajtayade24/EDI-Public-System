package com.projects.complaintManagementSystem.dto.response.complaint;

import lombok.*;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class CitizenComplaintResponse {

    private String complaintId; // better than exposing DB id
    private String title;
    private String description;
    private String ocrText;

    private String category;
    private String priority;
    private String status;

    private String department;

    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private String locationHint;

    private ComplaintStatusHistoryResponse statusHistory;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean overdue;
}
