package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.enums.ComplaintStatusType;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintStatusHistoryRequestDto {

    @NotNull(message = "complaintId is required")
    private Long complaintId;

    @NotNull(message = "status is required")
    private ComplaintStatusType status;

    @NotBlank(message = "remarks is required")
    @Size(max = 1000, message = "remarks must not exceed 1000 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String remarks;
}
