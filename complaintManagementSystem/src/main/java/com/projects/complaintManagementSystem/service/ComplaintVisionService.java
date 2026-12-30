package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.dto.response.CvAnalysisResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ComplaintVisionService {
    CvAnalysisResponse analyzeImage(MultipartFile file, String complaintText) throws IOException;
}