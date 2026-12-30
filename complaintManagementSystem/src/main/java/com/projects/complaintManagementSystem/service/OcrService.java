package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.OcrResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface OcrService {
    OcrResponseDto extractText(MultipartFile file) throws IOException;
}