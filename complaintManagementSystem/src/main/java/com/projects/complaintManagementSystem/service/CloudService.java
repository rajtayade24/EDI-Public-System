package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.CloudUploadResult;
import org.springframework.web.multipart.MultipartFile;

public interface CloudService {
    CloudUploadResult uploadFile(MultipartFile file);
    void deleteFile(String publicId);
    void deleteFile(String publicId, String resourceType);
}