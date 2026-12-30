package com.projects.complaintManagementSystem.dto.response.coin;

import java.time.LocalDateTime;

public record SuperCoinWalletResponseDto(
        Long id,
        Long userId,
        Long balance,
        Long totalEarned,
        Long totalSpent,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
