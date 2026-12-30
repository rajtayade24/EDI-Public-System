package com.projects.complaintManagementSystem.dto.response.complaint;

import com.projects.complaintManagementSystem.dto.response.user.UserPublicResponseDto;

import java.time.LocalDateTime;

public record ComplaintTransferHistoryResponseDto(
        Long id,
        UserPublicResponseDto fromOfficer,
        UserPublicResponseDto toOfficer,
        UserPublicResponseDto transferredBy,
        String reason,
        LocalDateTime transferredAt
) {}
