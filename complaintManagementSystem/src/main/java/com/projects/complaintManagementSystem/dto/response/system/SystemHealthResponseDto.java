package com.projects.complaintManagementSystem.dto.response.system;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemHealthResponseDto {

    private String overallStatus;
    private LocalDateTime checkedAt;
    private Map<String, DependencyHealthDto> dependencies;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DependencyHealthDto {
        private String status;
        private String detail;
        private long responseTimeMs;
    }
}
