package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
public class ComplaintStatusUpdateRequest {

    @NotNull(message = "status is required")
    private ComplaintStatusType status;

    @Size(max = 1000, message = "remarks must not exceed 1000 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String remarks;

    public static ComplaintStatusUpdateRequest fromLegacy(UpdateComplaintStatusRequest legacy) {
        if (legacy == null) {
            return null;
        }
        return ComplaintStatusUpdateRequest.builder()
                .status(legacy.getStatus())
                .remarks(legacy.getRemarks())
                .build();
    }
}
