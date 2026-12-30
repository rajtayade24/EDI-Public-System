package com.projects.complaintManagementSystem.dto.response.common;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintFileResponseDto {
    private String url;
    private String publicId;
    private String resourceType;
}
