package com.projects.complaintManagementSystem.dto.response.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard structured error envelope returned across all API error responses")
public class ApiErrorResponse {

    @Schema(description = "Timestamp when error was produced", example = "2026-04-01T10:15:30")
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "Spring HttpStatus enum name", example = "BAD_REQUEST")
    private String statusCode;

    @Schema(description = "Machine-readable application error code", example = "VALIDATION_ERROR")
    private String error;

    @Schema(description = "Human-readable safe error summary", example = "Validation failed for one or more fields")
    private String message;

    @Schema(description = "Request path that failed", example = "/api/complaints/analyze")
    private String path;

    @Schema(description = "Optional per-field validation error list")
    private List<FieldErrorDto> fieldErrors;

    public static ApiErrorResponse of(HttpStatus httpStatus, String errorCode, String message, String path) {
        return ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(httpStatus.value())
                .statusCode(httpStatus.name())
                .error(errorCode)
                .message(message)
                .path(path)
                .build();
    }

    public static ApiErrorResponse validation(String message, String path, List<FieldErrorDto> fieldErrors) {
        return ApiErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .statusCode(HttpStatus.BAD_REQUEST.name())
                .error("VALIDATION_ERROR")
                .message(message)
                .path(path)
                .fieldErrors(fieldErrors)
                .build();
    }
}
