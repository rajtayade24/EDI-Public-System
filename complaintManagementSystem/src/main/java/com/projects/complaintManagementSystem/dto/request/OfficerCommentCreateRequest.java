package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.enums.CommentVisibilityType;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
public class OfficerCommentCreateRequest {

    @NotBlank(message = "message is required")
    @Size(max = 2000, message = "message must not exceed 2000 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_TEXT_REGEX, message = ValidationPatterns.SAFE_TEXT_MESSAGE)
    private String message;

    @NotNull(message = "visibility is required")
    private CommentVisibilityType visibility;
}
