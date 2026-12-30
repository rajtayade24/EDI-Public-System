package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.regex.Pattern;

///  WITH REDIS ///
@Service
@Slf4j
@RequiredArgsConstructor
public class SmsOtpService {

    private final UserRepository userRepository;
    private final RedisOtpStoreService redisOtpStoreService;
    private  final  AuditLogService auditLogService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${otp.ttl.seconds:300}")
    private long ttlSeconds;

    @Value("${twilio.accountSid}")
    private String accountSid;

    @Value("${twilio.authToken}")
    private String authToken;

    @Value("${twilio.fromNumber}")
    private String fromNumber;

    private static final Pattern E164_RX = Pattern.compile("^\\+[1-9]\\d{6,14}$");
    private static final Pattern LOCAL_10_DIGIT = Pattern.compile("^\\d{10}$");

    @PostConstruct
    public void init() {
        if (accountSid == null || accountSid.isBlank() || authToken == null || authToken.isBlank()) {
            log.warn("Twilio credentials not configured.");
            return;
        }
        Twilio.init(accountSid, authToken);
    }

    public String normalize(String mobile) {
        if (mobile == null) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        mobile = mobile.trim();

        if (E164_RX.matcher(mobile).matches()) {
            return mobile;
        }

        if (LOCAL_10_DIGIT.matcher(mobile).matches()) {
            return "+91" + mobile;
        }

        throw new IllegalArgumentException("Provide a valid mobile number in E.164 format or 10-digit Indian number.");
    }

    private String generateOtp() {
        int num = secureRandom.nextInt(1_000_000);
        return String.format("%06d", num);
    }

    @Transactional
    public void sendOtp(String mobile) {
        String normalized = normalize(mobile);

        if (userRepository.findByMobile(normalized).isPresent()) {
            throw new IllegalArgumentException("Mobile number already exists");
        }

        if (fromNumber == null || fromNumber.isBlank()) {
            throw new IllegalStateException("twilio.fromNumber not configured");
        }

        String otp = generateOtp();
        redisOtpStoreService.saveOtp(normalized, otp, Duration.ofSeconds(ttlSeconds));

        String smsBody = "Your verification code is " + otp +
                ". Valid for " + (ttlSeconds / 60) + " minutes.";

        try {
            Message.creator(
                    new PhoneNumber(normalized),
                    new PhoneNumber(fromNumber),
                    smsBody
            ).create();

            log.info("Mobile OTP dispatched");

//            auditLogService.logAudit(
//                    user,
//                    ActionType.SEND_OTP,
//                    EntityNameType.MOBILE_OTP,
//                    user.getId(),
//                    null,
//                    mobile,
//                    "Mobile OTP sent"
//            );
        } catch (Exception e) {
            redisOtpStoreService.deleteOtp(normalized);
            throw new RuntimeException("Failed to send mobile OTP", e);
        }
    }

    @Transactional
    public boolean verifyOtp(String mobile, String submittedOtp) {
        String normalized = normalize(mobile);

        if (!redisOtpStoreService.otpExists(normalized)) {
            return false;
        }

        if (redisOtpStoreService.isMaxAttemptsReached(normalized)) {
            redisOtpStoreService.deleteOtp(normalized);
            return false;
        }

        boolean ok = redisOtpStoreService.otpMatches(normalized, submittedOtp);

        if (ok) {
            redisOtpStoreService.deleteOtp(normalized);
            redisOtpStoreService.markVerified(normalized, Duration.ofMinutes(15));
//            auditLogService.logAction(
//                    user,
//                    ActionType.VERIFY_OTP,
//                    EntityNameType.EMAIL_OTP,
//                    user.getId(),
//                    null,
//                    null,
//                    "OTP verified successfully"
//            );
            return true;
        }

        redisOtpStoreService.incrementAttempts(normalized);

        if (redisOtpStoreService.isMaxAttemptsReached(normalized)) {
            redisOtpStoreService.deleteOtp(normalized);
        }

        redisOtpStoreService.printOtpDebugInfo(normalized);
        return false;
    }

    public boolean isVerified(String mobile) {
        return redisOtpStoreService.isVerified(normalize(mobile));
    }

    public void consumeVerified(String mobile) {
        redisOtpStoreService.consumeVerified(normalize(mobile));
    }

    public long getRemainingAttempts(String mobile) {
        return redisOtpStoreService.getRemainingAttempts(normalize(mobile));
    }

    public long getOtpExpirySeconds(String mobile) {
        return redisOtpStoreService.getOtpExpirySeconds(normalize(mobile));
    }

}

/// WITHOUT REDIS    ///
//    public void sendOtp(String mobile) {
//        String normalized = normalize(mobile);
//
//        if (userRepository.findByMobile(normalized).isPresent()) {
//            throw new IllegalArgumentException("Mobile number already exists");
//        }
//
//        if (fromNumber == null || fromNumber.isBlank()) {
//            throw new IllegalStateException("twilio.fromNumber not configured");
//        }
//
//        String otp = generateOtp();
//        Instant expiresAt = Instant.now().plusSeconds(ttlSeconds);
//
//        otpStore.put(normalized, new OtpData(otp, expiresAt, 0));
//
//        String smsBody = "Your verification code is " + otp +
//                ". Valid for " + (ttlSeconds / 60) + " minutes.";
//
//        try {
//            Message.creator(
//                    new PhoneNumber(normalized),
//                    new PhoneNumber(fromNumber),
//                    smsBody
//            ).create();
//
//            log.info("OTP sent to mobile {}", normalized);
//        } catch (Exception e) {
//            otpStore.remove(normalized);
//            log.error("Failed to send SMS OTP to {} : {}", normalized, e.getMessage(), e);
//            throw new RuntimeException("Failed to send mobile OTP", e);
//        }
//    }

//    public boolean verifyOtp(String mobile, String submittedOtp) {
//        String normalized = normalize(mobile);
//        OtpData data = otpStore.get(normalized);
//
//        if (data == null) {
//            return false;
//        }
//
//        if (Instant.now().isAfter(data.getExpiresAt())) {
//            otpStore.remove(normalized);
//            return false;
//        }
//
//        data.incrementAttempts();
//        if (data.getAttempts() > maxAttempts) {
//            otpStore.remove(normalized);
//            return false;
//        }
//
//        boolean ok = data.getCode().equals(submittedOtp);
//        if (ok) {
//            otpStore.remove(normalized);
//            verifiedStore.put(normalized, Instant.now().plusSeconds(15 * 60));
//        }
//
//        return ok;
//    }

//    public boolean isVerified(String mobile) {
//        String normalized = normalize(mobile);
//        Instant expiry = verifiedStore.get(normalized);
//
//        if (expiry == null) {
//            return false;
//        }
//
//        if (Instant.now().isAfter(expiry)) {
//            verifiedStore.remove(normalized);
//            return false;
//        }
//
//        return true;
//    }
//
//    public void consumeVerified(String mobile) {
//        String normalized = normalize(mobile);
//        verifiedStore.remove(normalized);
//    }
