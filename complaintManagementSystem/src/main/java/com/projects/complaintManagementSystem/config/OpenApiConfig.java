package com.projects.complaintManagementSystem.config;

import com.projects.complaintManagementSystem.dto.response.common.ApiErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * OpenAPI 3 configuration grouping endpoints by domain role/subsystem and attaching
 * standard bearer JWT security and ApiErrorResponse error documentation.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI complaintManagementOpenAPI() {
        Components components = new Components()
                .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                        .name(BEARER_SCHEME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT Bearer token obtained from /api/auth/login or /api/auth/signup/start"));

        ModelConverters.getInstance()
                .readAllAsResolvedSchema(ApiErrorResponse.class)
                .referencedSchemas
                .forEach(components::addSchemas);

        Schema<?> apiErrorSchema = new Schema<>().$ref("#/components/schemas/ApiErrorResponse");
        components.addSchemas("ApiErrorResponse", ModelConverters.getInstance()
                .readAllAsResolvedSchema(ApiErrorResponse.class).schema);

        components.addResponses("BadRequestError", errorResponse("Validation or malformed request error", 400, "BAD_REQUEST", "VALIDATION_ERROR", "Validation failed for one or more fields.", apiErrorSchema));
        components.addResponses("UnauthorizedError", errorResponse("Authentication required or invalid token", 401, "UNAUTHORIZED", "UNAUTHENTICATED", "Authentication required", apiErrorSchema));
        components.addResponses("ForbiddenError", errorResponse("Insufficient role or resource ownership", 403, "FORBIDDEN", "ACCESS_DENIED", "Access denied. You don't have permission to perform this action.", apiErrorSchema));
        components.addResponses("NotFoundError", errorResponse("Requested resource not found", 404, "NOT_FOUND", "RESOURCE_NOT_FOUND", "Requested resource not found.", apiErrorSchema));
        components.addResponses("ConflictError", errorResponse("Resource state or uniqueness conflict", 409, "CONFLICT", "CONFLICT", "Request conflicts with the current resource state.", apiErrorSchema));

        return new OpenAPI()
                .info(new Info()
                        .title("Civic Complaint Management System API")
                        .version("1.8.0")
                        .description("REST API specification for Authentication, Citizen, Officer, Department Admin, "
                                + "Super Admin, Notifications, Reports, and Integrations. Examples use synthetic dummy data only."))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME))
                .components(components);
    }

    @Bean
    public OpenApiCustomizer globalErrorResponsesCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths().values().forEach(pathItem -> pathItem.readOperations().forEach(op -> {
                var responses = op.getResponses();
                responses.putIfAbsent("400", new ApiResponse().$ref("#/components/responses/BadRequestError"));
                responses.putIfAbsent("401", new ApiResponse().$ref("#/components/responses/UnauthorizedError"));
                responses.putIfAbsent("403", new ApiResponse().$ref("#/components/responses/ForbiddenError"));
                responses.putIfAbsent("404", new ApiResponse().$ref("#/components/responses/NotFoundError"));
                responses.putIfAbsent("409", new ApiResponse().$ref("#/components/responses/ConflictError"));
            }));
        };
    }

    @Bean
    public GroupedOpenApi authenticationApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("authentication")
                .displayName("Authentication")
                .pathsToMatch("/api/auth/**", "/api/otp/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi citizenApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("citizen")
                .displayName("Citizen")
                .pathsToMatch("/api/citizen/**", "/api/complaints/**", "/api/feedback/**", "/api/search/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi officerApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("officer")
                .displayName("Officer")
                .pathsToMatch("/api/officer/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi departmentAdminApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("department-admin")
                .displayName("Department Admin")
                .pathsToMatch("/api/admin/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi superAdminApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("super-admin")
                .displayName("Super Admin")
                .pathsToMatch("/api/super-admin/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi notificationsApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("notifications")
                .displayName("Notifications")
                .pathsToMatch("/api/notifications/**", "/api/fcm/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi reportsApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("reports")
                .displayName("Reports")
                .pathsToMatch("/api/reports/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    @Bean
    public GroupedOpenApi integrationsApiGroup(OpenApiCustomizer globalErrorResponsesCustomizer) {
        return GroupedOpenApi.builder()
                .group("integrations")
                .displayName("Integrations")
                .pathsToMatch("/api/vision/**", "/api/ocr/**", "/api/maps/**")
                .addOpenApiCustomizer(globalErrorResponsesCustomizer)
                .build();
    }

    private ApiResponse errorResponse(String description, int status, String httpStatusName, String errorCode, String message, Schema<?> refSchema) {
        Map<String, Object> example = Map.of(
                "timestamp", "2026-04-01T10:15:30",
                "status", status,
                "statusCode", httpStatusName,
                "error", errorCode,
                "message", message,
                "path", "/api/example"
        );
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType(
                        org.springframework.http.MediaType.APPLICATION_JSON_VALUE,
                        new MediaType().schema(refSchema).example(example)
                ));
    }
}
