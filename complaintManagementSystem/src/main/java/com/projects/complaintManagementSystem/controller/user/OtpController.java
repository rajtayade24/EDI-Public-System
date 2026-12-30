package com.projects.complaintManagementSystem.controller.user;

import com.projects.complaintManagementSystem.dto.request.EmailOtpSendRequest;
import com.projects.complaintManagementSystem.dto.request.EmailOtpVerifyRequest;
import com.projects.complaintManagementSystem.dto.request.MobileOtpSendRequest;
import com.projects.complaintManagementSystem.dto.request.MobileOtpVerifyRequest;
import com.projects.complaintManagementSystem.dto.response.auth.OtpResponseDto;
import com.projects.complaintManagementSystem.service.EmailOtpService;
import com.projects.complaintManagementSystem.service.SmsOtpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/otp")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Mobile SMS and email OTP verification endpoints")
public class OtpController {

    private final SmsOtpService mobileOtpService;
    private final EmailOtpService emailOtpService;

    @Operation(summary = "Send mobile OTP", description = "Role: Public. Sends SMS OTP for signup or mobile verification.")
    @PostMapping("/mobile/send")
    public ResponseEntity<OtpResponseDto> sendMobileOtp(@Valid @RequestBody MobileOtpSendRequest request) {
        mobileOtpService.sendOtp(request.getMobile());
        return ResponseEntity.ok(OtpResponseDto.builder()
                .success(true)
                .message("OTP sent to mobile")
                .build());
    }

    @PostMapping("/mobile/verify")
    public ResponseEntity<OtpResponseDto> verifyMobileOtp(@Valid @RequestBody MobileOtpVerifyRequest request) {
        boolean verified = mobileOtpService.verifyOtp(request.getMobile(), request.getOtp());
        if (verified) {
            return ResponseEntity.ok(OtpResponseDto.builder()
                    .success(true)
                    .message("Mobile verified successfully")
                    .build());
        }
        return ResponseEntity.badRequest().body(OtpResponseDto.builder()
                .success(false)
                .message("Invalid or expired OTP")
                .build());
    }

    @PostMapping("/email/send")
    public ResponseEntity<OtpResponseDto> sendEmailOtp(@Valid @RequestBody EmailOtpSendRequest request) {
        emailOtpService.sendOtp(request.getEmail());
        return ResponseEntity.ok(OtpResponseDto.builder()
                .success(true)
                .message("OTP sent to email")
                .build());
    }

    @PostMapping("/email/verify")
    public ResponseEntity<OtpResponseDto> verifyEmailOtp(@Valid @RequestBody EmailOtpVerifyRequest request) {
        boolean verified = emailOtpService.verifyOtp(request.getEmail(), request.getOtp());
        if (verified) {
            return ResponseEntity.ok(OtpResponseDto.builder()
                    .success(true)
                    .message("Email verified successfully")
                    .build());
        }
        return ResponseEntity.badRequest().body(OtpResponseDto.builder()
                .success(false)
                .message("Invalid or expired OTP")
                .build());
    }
}
