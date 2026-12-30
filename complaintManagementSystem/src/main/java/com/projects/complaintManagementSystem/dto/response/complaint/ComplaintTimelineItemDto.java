package com.projects.complaintManagementSystem.dto.response.complaint;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComplaintTimelineItemDto {

    private Long id;
    private String status;
    private String remarks;
    private String imageUrl;
    private String imagePublicId;
    private String resourceType;
    private UserPublicResponseDto updatedBy;
    private LocalDateTime timestamp;
}
