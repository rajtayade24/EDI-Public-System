package com.projects.complaintManagementSystem.dto.response.complaint;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfficerAIResponse {
    private String predictedCategory;
    private String predictedPriority;
    private Double sentimentScore;
}
