package com.projects.complaintManagementSystem.dto.response.complaint;

import com.fasterxml.jackson.annotation.JsonInclude;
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
public class BulkAssignResponseDto {

    private int totalRequested;
    private int succeededCount;
    private int failedCount;
    private List<BulkAssignItemResultDto> results;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BulkAssignItemResultDto {
        private String complaintId;
        private Long officerId;
        private boolean success;
        private String errorCode;
        private String message;
        private ComplaintAssignmentResponseDto assignment;
    }
}
