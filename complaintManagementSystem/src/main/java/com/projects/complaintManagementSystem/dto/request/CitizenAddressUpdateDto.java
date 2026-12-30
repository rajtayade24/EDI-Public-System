package com.projects.complaintManagementSystem.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.AssertTrue;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class CitizenAddressUpdateDto {

    @Size(max = 100, message = "line1 must not exceed 100 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String line1;

    @Size(max = 200, message = "line2 must not exceed 200 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String line2;

    @Size(max = 100, message = "city must not exceed 100 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String city;

    @Size(max = 100, message = "state must not exceed 100 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String state;

    @Size(max = 12, message = "pincode must not exceed 12 characters")
    @Pattern(regexp = "^[A-Za-z0-9\\s-]*$", message = "pincode contains unsupported characters")
    private String pincode;

    @Size(max = 100, message = "country must not exceed 100 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    @Builder.Default
    private String country = "INDIA";

    public boolean isAllBlank() {
        return isBlank(line1) && isBlank(line2) && isBlank(city) && isBlank(state) && isBlank(pincode);
    }

    @AssertTrue(message = "Address must include line1, city, state, and pincode when address details are provided")
    public boolean isAddressCompleteWhenProvided() {
        if (isAllBlank()) {
            return true;
        }
        return !isBlank(line1) && !isBlank(city) && !isBlank(state) && !isBlank(pincode);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
