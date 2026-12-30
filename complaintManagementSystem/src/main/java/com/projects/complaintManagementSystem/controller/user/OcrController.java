package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.response.OcrResponseDto;
import com.projects.complaintManagementSystem.service.OcrService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/ocr")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@Tag(name = "Integrations", description = "OCR document text extraction endpoints")
@SecurityRequirement(name = "bearerAuth")
public class OcrController {

    private final OcrService ocrService;

    @Operation(summary = "Extract text from image/PDF", description = "Role: Authenticated.")
    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OcrResponseDto> extractText(
            @Parameter(description = "Document image or PDF") @RequestParam("file") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(ocrService.extractText(file));
    }

    @PostMapping(value = "/extract-and-return", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<OcrResponseDto> extractAndReturn(@RequestParam("file") MultipartFile file)
            throws IOException {
        return ResponseEntity.ok(ocrService.extractText(file));
    }
}
