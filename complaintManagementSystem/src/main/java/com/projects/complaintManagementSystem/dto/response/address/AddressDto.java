package com.projects.complaintManagementSystem.dto.response.address;

import com.projects.complaintManagementSystem.util.ValidationPatterns;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressDto {

    @Size(max = 200, message = "line1 must not exceed 200 characters")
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
}
