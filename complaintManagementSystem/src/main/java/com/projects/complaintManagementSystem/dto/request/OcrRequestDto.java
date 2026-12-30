package com.projects.complaintManagementSystem.dto.request;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class OcrRequestDto {
    private MultipartFile file;
}