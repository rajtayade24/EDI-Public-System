package com.projects.complaintManagementSystem.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackResponseDto {

    private Long id;

    private String  complaintId;
    private String complaintTitle;

    private Long userId;
    private String userName;

    private Integer rating;
    private String comment;

    private LocalDateTime createdAt;
}
