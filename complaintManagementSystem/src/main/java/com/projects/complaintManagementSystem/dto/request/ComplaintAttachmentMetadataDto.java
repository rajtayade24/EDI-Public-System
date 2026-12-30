package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintAttachmentMetadataDto {

    @NotBlank(message = "publicId is required")
    @Size(max = 255, message = "publicId must not exceed 255 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String publicId;

    @Size(max = 1000, message = "url must not exceed 1000 characters")
    private String url;

    @Size(max = 50, message = "resourceType must not exceed 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9/_-]*$", message = "resourceType contains unsupported characters")
    private String resourceType;

    @Size(max = 150, message = "fileName must not exceed 150 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String fileName;

    @Size(max = 100, message = "contentType must not exceed 100 characters")
    @Pattern(regexp = "^[A-Za-z0-9/+._-]*$", message = "contentType contains unsupported characters")
    private String contentType;

    @PositiveOrZero(message = "sizeBytes must not be negative")
    private Long sizeBytes;
}
