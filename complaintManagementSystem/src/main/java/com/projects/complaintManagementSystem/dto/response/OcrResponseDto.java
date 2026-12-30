package com.projects.complaintManagementSystem.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OcrResponseDto {
    private String extractedText;
    private boolean textFound;
    private int textLength;
}