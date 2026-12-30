package com.projects.complaintManagementSystem.dto.response;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CvAnalysisResponse {

    private String predictedLabel;
    private Double confidence;

    private boolean imageValid;
    private boolean blurry;
    private boolean duplicate;
    private boolean textMismatch;

    private Integer fraudScore;
    private String fraudLevel;

    private List<String> flags;
}