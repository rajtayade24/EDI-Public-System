package com.projects.complaintManagementSystem.dto.response.complaint;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIAnalysisResponseDto {
    Long id;
    String predictedCategory;
    String predictedPriority;
    Double sentimentScore;
    Boolean imageVerified;
    Double confidenceScore;
    Integer fraudScore;
    String fraudLevel;
    LocalDateTime processedAt;
}
