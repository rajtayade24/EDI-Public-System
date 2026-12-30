package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignComplaintRequest {

    @NotNull(message = "officerId is required")
    private Long officerId;

    @Size(max = 500, message = "remarks must not exceed 500 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String remarks;
}
