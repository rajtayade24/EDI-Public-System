package com.projects.complaintManagementSystem.messaging.dto;

import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.enums.PriorityType;
import com.projects.complaintManagementSystem.messaging.ComplaintEventType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintEvent {

    @Enumerated(EnumType.STRING)
    private ComplaintEventType eventType;

    private Long complaintDbId;
    private String complaintId;

    private Long userId;
    private Long officerId;

    private String title;
    private String description;
    private String department;
    private String category;

    private PriorityType priority;
    private ComplaintStatusType status;

    private Double latitude;
    private Double longitude;
    private String locationHint;

    private String primaryImageUrl;
    private String imagePublicId;
    private String resourceType;

    private LocalDateTime createdAt;

    private Map<String, Object> metadata;
}