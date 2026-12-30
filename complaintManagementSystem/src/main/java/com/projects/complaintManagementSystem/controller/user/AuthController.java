package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.request.CitizenProfileUpdateRequest;
import com.projects.complaintManagementSystem.dto.response.address.AddressDto;
import com.projects.complaintManagementSystem.dto.request.CreateUserRequestDto;
import com.projects.complaintManagementSystem.dto.request.LoginRequest;
import com.projects.complaintManagementSystem.dto.response.auth.AuthResponse;
import com.projects.complaintManagementSystem.dto.response.user.UserDto;
import com.projects.complaintManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Public signup/login and authenticated session profile endpoints")
public class AuthController {

    private final UserService userService;

    @Operation(summary = "Start citizen signup", description = "Role: Public. Registers a new CITIZEN account after OTP verification.")
    @PostMapping("/signup/start")
    public ResponseEntity<AuthResponse> createNewUser(@Valid @RequestBody CreateUserRequestDto createUserDto) {
        AuthResponse created = userService.createUser(createUserDto);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "Authenticate user", description = "Role: Public (all roles). Returns JWT token and authenticated user metadata.")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    @Operation(summary = "Get current authenticated user", description = "Role: Authenticated (any role).", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(userService.me(authentication));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDto> updateMyProfile(
            @Valid @RequestBody CitizenProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateMyProfile(request));
    }

    @PatchMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserDto> patchMyProfile(
            @Valid @RequestBody CitizenProfileUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateMyProfile(request));
    }

//    @PostMapping("/verify-mobile")
//    public ResponseEntity<?> verifyMobile(@RequestBody OtpRequest req) {
//
//        boolean valid = otpService.verify(req.getMobile(), req.getOtp());
//
//        if (!valid) {
//            throw new RuntimeException("Invalid OTP");
//        }
//
//        User user = userRepository.findByMobile(req.getMobile())
//                .orElseThrow();
//
//        user.setMobileVerified(true);
//
//        // Activate if verified
//        if (user.isMobileVerified() || user.isEmailVerified()) {
//            user.setAccountStatus(AccountStatus.ACTIVE);
//        }
//
//        userRepository.save(user);
//
//        return ResponseEntity.ok("Mobile verified");
//    }
//
//    @PostMapping("/verify-mobile")
//    public ResponseEntity<?> verifyMobile(@RequestBody OtpRequest req) {
//
//        boolean valid = otpService.verify(req.getMobile(), req.getOtp());
//
//        if (!valid) {
//            throw new RuntimeException("Invalid OTP");
//        }
//
//        User user = userRepository.findByMobile(req.getMobile())
//                .orElseThrow();
//
//        user.setMobileVerified(true);
//
//        // Activate if verified
//        if (user.isMobileVerified() || user.isEmailVerified()) {
//            user.setAccountStatus(AccountStatus.ACTIVE);
//        }
//
//        userRepository.save(user);
//
//        return ResponseEntity.ok("Mobile verified");
//    }

    @GetMapping("/addresses")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AddressDto>> getUserAddresses() {
        return ResponseEntity.ok(userService.getAddresses());
    }
}
