package com.projects.complaintManagementSystem.dto.response.complaint;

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
public class ComplaintCommentResponseDto {

    private Long id;
    private UserPublicResponseDto author;
    private String message;
    private boolean visibleToCitizen;
    private LocalDateTime createdAt;
}
