package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintStatusHistoryResponse {
    private Long id;
    private String status;
    private String remarks;
    String imageUrl;
    String imagePublicId;
    String resourceType;
    private LocalDateTime updatedAt;
    UserPublicResponseDto updatedBy;
}