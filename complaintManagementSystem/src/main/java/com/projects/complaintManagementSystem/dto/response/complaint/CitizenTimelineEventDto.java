package com.projects.complaintManagementSystem.dto.response.complaint;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Citizen-safe timeline event combining official status changes and citizen-visible comments.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CitizenTimelineEventDto {

    private String eventType;
    private String status;
    private String message;
    private String imageUrl;
    private String resourceType;
    private String actorRole;
    private LocalDateTime timestamp;
}
