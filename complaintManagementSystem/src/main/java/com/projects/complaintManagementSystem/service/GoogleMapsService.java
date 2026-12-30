package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.googleMap.DistanceResponseDto;
import com.projects.complaintManagementSystem.dto.response.googleMap.GeoLocationResponseDto;

public interface GoogleMapsService {
    GeoLocationResponseDto geocodeAddress(String address);
    GeoLocationResponseDto reverseGeocode(Double latitude, Double longitude);
    DistanceResponseDto getDistance(String origin, String destination);
}