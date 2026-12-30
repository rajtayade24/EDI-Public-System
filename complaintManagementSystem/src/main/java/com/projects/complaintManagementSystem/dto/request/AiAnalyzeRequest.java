package com.projects.complaintManagementSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalyzeRequest {

    @JsonProperty("request_id")
    private String requestId;

    @NotBlank(message = "complaint_text is required")
    @Size(max = 3000, message = "complaint_text must not exceed 3000 characters")
    @JsonProperty("complaint_text")
    private String complaintText;

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;

    @Size(max = 255)
    @JsonProperty("location_hint")
    private String locationHint;
}
