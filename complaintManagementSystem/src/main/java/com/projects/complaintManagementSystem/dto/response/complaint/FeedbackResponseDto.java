package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;

import java.time.LocalDateTime;

public record FeedbackResponseDto(
        Long id,
        UserPublicResponseDto user,
        Integer rating,
        String comment,
        LocalDateTime createdAt
) {}
