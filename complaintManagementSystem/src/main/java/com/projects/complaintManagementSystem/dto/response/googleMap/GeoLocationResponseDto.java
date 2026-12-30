package com.projects.complaintManagementSystem.dto.response.googleMap;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeoLocationResponseDto {
    private String formattedAddress;
    private Double latitude;
    private Double longitude;
}