package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkAssignRequest {

    @NotEmpty(message = "items must not be empty")
    @Size(max = 50, message = "bulk assignment batch must not exceed 50 items")
    @Valid
    private List<BulkAssignItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BulkAssignItemRequest {

        @NotBlank(message = "complaintId is required")
        @Size(max = 64, message = "complaintId must not exceed 64 characters")
        @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
        private String complaintId;

        @NotNull(message = "officerId is required")
        private Long officerId;

        @Size(max = 500, message = "remarks must not exceed 500 characters")
        @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
        private String remarks;
    }
}
