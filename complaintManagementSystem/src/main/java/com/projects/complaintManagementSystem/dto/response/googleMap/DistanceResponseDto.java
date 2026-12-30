package com.projects.complaintManagementSystem.dto.response.googleMap;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DistanceResponseDto {
    private String origin;
    private String destination;
    private String distanceText;
    private Long distanceMeters;
    private String durationText;
    private Long durationSeconds;
}