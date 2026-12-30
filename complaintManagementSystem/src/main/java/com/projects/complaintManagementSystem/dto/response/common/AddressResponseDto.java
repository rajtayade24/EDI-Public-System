package com.projects.complaintManagementSystem.dto.response.common;

public record AddressResponseDto(
        Long id,
        String line1,
        String line2,
        String city,
        String state,
        String pincode,
        String country
) {}