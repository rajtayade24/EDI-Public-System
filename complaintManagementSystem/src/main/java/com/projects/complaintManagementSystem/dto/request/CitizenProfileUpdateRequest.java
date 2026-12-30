package com.projects.complaintManagementSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Strict allowlisted profile update payload for authenticated citizens.
 * Unknown or privileged fields (role, accountStatusType, email, department, verification flags) are rejected.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CitizenProfileUpdateRequest {

    @NotBlank(message = "firstName is required")
    @Size(max = 50, message = "firstName must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String firstName;

    @Size(max = 50, message = "middleName must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String middleName;

    @NotBlank(message = "lastName is required")
    @Size(max = 50, message = "lastName must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String lastName;

    @NotBlank(message = "mobile is required")
    @Size(min = 7, max = 20, message = "mobile must be between 7 and 20 characters")
    @Pattern(regexp = "^[+]?[0-9\\s-]{7,20}$", message = ValidationPatterns.EMAIL_MOBILE_OR_PLAIN_DIGITS_MSG)
    private String mobile;

    @Valid
    @Size(max = 10, message = "addresses must not exceed 10 entries")
    private List<CitizenAddressUpdateDto> addresses;

    @JsonIgnore
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Builder.Default
    private List<String> unsupportedFields = new ArrayList<>();

    @JsonAnySetter
    public void captureUnsupportedField(String name, Object value) {
        if (this.unsupportedFields == null) {
            this.unsupportedFields = new ArrayList<>();
        }
        this.unsupportedFields.add(name);
    }

    @JsonIgnore
    @AssertTrue(message = "Request contains unsupported or non-updatable profile fields")
    public boolean isOnlyAllowlistedFieldsPresent() {
        return unsupportedFields == null || unsupportedFields.isEmpty();
    }
}
