package com.projects.complaintManagementSystem.controller.superAdmin;

import com.projects.complaintManagementSystem.service.PdfReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Downloadable PDF complaint report endpoints")
@SecurityRequirement(name = "bearerAuth")
public class PdfReportController {

    private final PdfReportService pdfReportService;

    @Operation(summary = "Download complaint PDF report", description = "Role: Authenticated (authorized owner, assigned officer, department admin, or super admin).")
    @GetMapping("/complaints/{complaintId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> downloadComplaintReport(@PathVariable String complaintId) {
        ByteArrayOutputStream pdf = pdfReportService.generateComplaintReport(complaintId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("complaint-" + complaintId + ".pdf")
                .build());

        return new ResponseEntity<>(pdf.toByteArray(), headers, HttpStatus.OK);
    }
}