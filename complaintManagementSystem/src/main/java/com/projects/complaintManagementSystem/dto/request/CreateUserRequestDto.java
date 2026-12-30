package com.projects.complaintManagementSystem.dto.request;

import com.projects.complaintManagementSystem.dto.response.address.AddressDto;
import com.projects.complaintManagementSystem.util.ValidationPatterns;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "Citizen signup start payload")
public class CreateUserRequestDto {

    @Schema(description = "Given first name", example = "Aarav")
    @NotBlank(message = "firstName is required")
    @Size(max = 50, message = "firstName must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String firstName;

    @Schema(description = "Optional middle name", example = "Kumar")
    @Size(max = 50, message = "middleName must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String middleName;

    @Schema(description = "Family last name", example = "Sharma")
    @NotBlank(message = "lastName is required")
    @Size(max = 50, message = "lastName must not exceed 50 characters")
    @Pattern(regexp = ValidationPatterns.SAFE_SINGLE_LINE_REGEX, message = ValidationPatterns.SAFE_SINGLE_LINE_MESSAGE)
    private String lastName;

    @Schema(description = "10-digit Indian mobile number", example = "9000000001")
    @NotBlank(message = "mobile is required")
    @Size(min = 10, max = 16, message = "mobile must be between 10 and 16 characters")
    @Pattern(regexp = "^[+0-9\\s-]{10,16}$", message = "must be a valid mobile number")
    private String mobile;

    @Schema(description = "Citizen email address", example = "citizen@example.test")
    @NotBlank(message = "email is required")
    @Email(message = "must be a valid email address")
    @Size(max = 254, message = "email must not exceed 254 characters")
    private String email;

    @Schema(description = "Account password (6-100 characters)", example = "DemoPass#123")
    @NotBlank(message = "password is required")
    @Size(min = 6, max = 100, message = "password must be between 6 and 100 characters")
    private String password;

    @Schema(description = "Optional initial citizen addresses")
    @Valid
    @Size(max = 10, message = "at most 10 addresses may be submitted")
    private List<AddressDto> addresses = new ArrayList<>();
}
