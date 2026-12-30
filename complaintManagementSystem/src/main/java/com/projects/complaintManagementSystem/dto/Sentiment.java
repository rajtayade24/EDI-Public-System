package com.projects.complaintManagementSystem.dto;

import lombok.Data;

@Data
public class Sentiment {
    private String label;
    private Double score;
}