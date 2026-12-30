package com.projects.complaintManagementSystem.dto.response.complaint.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Advisory AI triage response returned by Flask AI service and echoed with correlation ID")
public class AiAnalysisResponse {

    @Schema(description = "Backend-generated correlation request ID", example = "req-demo-0001")
    @JsonProperty("request_id")
    private String requestId;

    @Schema(description = "Echoed complaint identifier when mapped", example = "CMP-DEMO001")
    @JsonProperty("complaint_id")
    private String complaintId;

    @Schema(description = "Analyzed complaint text snippet", example = "Streetlight failure near Civic Market Gate 2")
    @JsonProperty("complaint_text")
    private String complaintText;

    private AnalysisResult analysis;

    @JsonProperty("risk_assessment")
    private RiskAssessment riskAssessment;

    @Schema(description = "Advisory heuristic risk score (0-100)", example = "12")
    @JsonProperty("risk_score")
    private Integer riskScore;

    @Schema(description = "Advisory risk level label", example = "SAFE")
    @JsonProperty("risk_level")
    private String riskLevel;

    @JsonProperty("risk_flags")
    private List<String> riskFlags;

    @JsonProperty("fraud_score")
    private Integer fraudScore;

    @JsonProperty("fraud_level")
    private String fraudLevel;

    @JsonProperty("fraud_flags")
    private List<String> fraudFlags;

    @Schema(description = "Whether manual officer/admin review is recommended", example = "false")
    @JsonProperty("manual_review_recommended")
    private Boolean manualReviewRecommended;

    @Schema(description = "Indicates AI output is strictly advisory and never overrides Spring lifecycle rules", example = "true")
    @JsonProperty("advisory_only")
    private Boolean advisoryOnly;

    @Schema(description = "Advisory triage state", example = "UNDER_REVIEW")
    private String status;

    @JsonProperty("model_metadata")
    private ModelMetadata modelMetadata;

    @JsonProperty("processing_metadata")
    private ProcessingMetadata processingMetadata;

    @JsonProperty("created_at")
    private String createdAt;

    private LocationData location;

    public int resolveRiskScore() {
        if (riskAssessment != null && riskAssessment.getRiskScore() != null) {
            return riskAssessment.getRiskScore();
        }
        if (riskScore != null) {
            return riskScore;
        }
        return fraudScore != null ? fraudScore : 0;
    }

    public String resolveRiskLevel() {
        if (riskAssessment != null && riskAssessment.getRiskLevel() != null) {
            return riskAssessment.getRiskLevel();
        }
        if (riskLevel != null) {
            return riskLevel;
        }
        return fraudLevel != null ? fraudLevel : "SAFE";
    }

    public boolean isManualReviewFlagged() {
        if (riskAssessment != null && Boolean.TRUE.equals(riskAssessment.getManualReviewRecommended())) {
            return true;
        }
        if (Boolean.TRUE.equals(manualReviewRecommended)) {
            return true;
        }
        String level = resolveRiskLevel();
        return "HIGH_RISK".equalsIgnoreCase(level) || "MEDIUM_RISK".equalsIgnoreCase(level);
    }

    public Double resolveCalibratedConfidence() {
        if (modelMetadata == null
                || !Boolean.TRUE.equals(modelMetadata.getCalibrationImplemented())
                || modelMetadata.getCalibratedProbabilities() == null
                || modelMetadata.getCalibratedProbabilities().isEmpty()) {
            return null;
        }
        return modelMetadata.getCalibratedProbabilities().values().stream()
                .filter(v -> v != null)
                .max(Double::compareTo)
                .orElse(null);
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AnalysisResult {
        private String department;
        private SentimentResult sentiment;
        private String priority;
        private List<String> keywords;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SentimentResult {
        private String label;
        private Double score;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RiskAssessment {
        @JsonProperty("risk_score")
        private Integer riskScore;

        @JsonProperty("risk_level")
        private String riskLevel;

        @JsonProperty("risk_flags")
        private List<String> riskFlags;

        @JsonProperty("manual_review_recommended")
        private Boolean manualReviewRecommended;

        @JsonProperty("advisory_only")
        private Boolean advisoryOnly;

        @JsonProperty("rejection_permitted")
        private Boolean rejectionPermitted;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ModelMetadata {
        @JsonProperty("department_model_version")
        private String departmentModelVersion;

        @JsonProperty("priority_model_version")
        private String priorityModelVersion;

        @JsonProperty("sentiment_model")
        private String sentimentModel;

        @JsonProperty("calibration_implemented")
        private Boolean calibrationImplemented;

        @JsonProperty("calibrated_probabilities")
        private Map<String, Double> calibratedProbabilities;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProcessingMetadata {
        @JsonProperty("request_id")
        private String requestId;

        @JsonProperty("processed_at")
        private String processedAt;

        @JsonProperty("duration_ms")
        private Long durationMs;

        @JsonProperty("image_provided")
        private Boolean imageProvided;

        @JsonProperty("image_validated")
        private Boolean imageValidated;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LocationData {
        private Double latitude;
        private Double longitude;

        @JsonProperty("location_hint")
        private String locationHint;
    }
}
