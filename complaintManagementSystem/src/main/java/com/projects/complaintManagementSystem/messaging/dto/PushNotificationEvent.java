package com.projects.complaintManagementSystem.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PushNotificationEvent {
    private String eventType;     // COMPLAINT_CREATED, COMPLAINT_ASSIGNED, STATUS_UPDATED, RESOLVED, DELETED
    private Long userId;
    private Long officerId;
    private String title;
    private String body;
    private String complaintId;
    private Map<String, String> data;
}