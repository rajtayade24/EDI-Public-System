package com.projects.complaintManagementSystem.dto;

import lombok.Data;

@Data
public class AnalysisResult {

    private String department;
    private String predictedCategory;
    private String priority;
    private Sentiment sentiment;
    private Boolean imageVerified;
    private String fraudLevel;
}