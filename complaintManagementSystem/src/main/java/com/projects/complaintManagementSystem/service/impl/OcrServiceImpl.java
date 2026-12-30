package com.projects.complaintManagementSystem.service.impl;

import com.google.cloud.vision.v1.AnnotateImageRequest;
import com.google.cloud.vision.v1.AnnotateImageResponse;
import com.google.cloud.vision.v1.Feature;
import com.google.cloud.vision.v1.Image;
import com.google.cloud.vision.v1.ImageAnnotatorClient;
import com.google.protobuf.ByteString;
import com.projects.complaintManagementSystem.dto.response.OcrResponseDto;
import com.projects.complaintManagementSystem.enums.ActionType;
import com.projects.complaintManagementSystem.enums.EntityNameType;
import com.projects.complaintManagementSystem.service.AuditLogService;
import com.projects.complaintManagementSystem.service.OcrService;
import com.projects.complaintManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class OcrServiceImpl implements OcrService {

    private final ImageAnnotatorClient imageAnnotatorClient;
    private final UserService userService;
    private final AuditLogService auditLogService;

    @Override
    public OcrResponseDto extractText(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        ByteString imgBytes = ByteString.readFrom(file.getInputStream());
        Image image = Image.newBuilder().setContent(imgBytes).build();

        Feature feature = Feature.newBuilder()
                .setType(Feature.Type.TEXT_DETECTION)
                .build();

        AnnotateImageRequest request = AnnotateImageRequest.newBuilder()
                .addFeatures(feature)
                .setImage(image)
                .build();

        AnnotateImageResponse response = imageAnnotatorClient
                .batchAnnotateImages(Collections.singletonList(request))
                .getResponsesList()
                .get(0);

        if (response.hasError()) {
            throw new RuntimeException("OCR failed: " + response.getError().getMessage());
        }

        String text = response.getTextAnnotationsCount() > 0
                ? response.getTextAnnotations(0).getDescription()
                : "";

        auditLogService.logAudit(
                userService.getCurrentUser(),
                ActionType.ANALYZE,
                EntityNameType.OCR,
//                complaint.getId(),
                null,
                null,
                "OCR completed",
                "Text extracted from image"
        );

        return OcrResponseDto.builder()
                .extractedText(text)
                .textFound(!text.isBlank())
                .textLength(text.length())
                .build();
    }
}