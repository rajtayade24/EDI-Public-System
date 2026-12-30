package com.projects.complaintManagementSystem.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CloudUploadResult {
    private String url;
    private String publicId;
    private String resourceType;
}