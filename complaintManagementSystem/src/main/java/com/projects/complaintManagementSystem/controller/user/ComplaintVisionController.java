package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.response.CvAnalysisResponse;
import com.projects.complaintManagementSystem.service.ComplaintVisionService;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/vision")
@RequiredArgsConstructor
@Validated
@Tag(name = "Integrations", description = "Computer-vision image inspection endpoint")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintVisionController {

    private final ComplaintVisionService complaintVisionService;

    @Operation(summary = "Inspect uploaded complaint image", description = "Role: Authenticated. Accepts multipart image `file` and optional `complaintText`.")
    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CvAnalysisResponse> analyze(
            @Parameter(description = "Image file (JPEG/PNG/WEBP)") @RequestParam("file") MultipartFile file,
            @Parameter(description = "Optional context text", example = "Broken water pipe near junction") @RequestParam(value = "complaintText", required = false)
            @Size(max = 3000, message = "complaintText must not exceed 3000 characters")
            @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
            String complaintText
    ) throws IOException {
        return ResponseEntity.ok(complaintVisionService.analyzeImage(file, complaintText));
    }
}
