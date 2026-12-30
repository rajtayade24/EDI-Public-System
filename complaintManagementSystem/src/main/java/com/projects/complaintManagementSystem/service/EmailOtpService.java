package com.projects.complaintManagementSystem.service;

import com.projects.complaintManagementSystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailOtpService {

    private final JavaMailSender mailSender;
    private final RedisOtpStoreService redisOtpStoreService;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${otp.ttl.seconds:300}")
    private long ttlSeconds;

    @Value("${spring.mail.from:}")
    private String defaultFrom;

    private static final Pattern EMAIL_RX = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public String normalize(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email is required");
        }

        email = email.trim().toLowerCase();

        if (!EMAIL_RX.matcher(email).matches()) {
            throw new IllegalArgumentException("Provide a valid email address");
        }

        return email;
    }

    private String generateOtp() {
        int num = secureRandom.nextInt(1_000_000);
        return String.format("%06d", num);
    }

    public void sendOtp(String email) {
        String normalized = normalize(email);

        if (userRepository.findByEmail(normalized).isPresent()) {
            throw new IllegalArgumentException("Email already exists");
        }

        String otp = generateOtp();
        redisOtpStoreService.saveOtp(normalized, otp, Duration.ofSeconds(ttlSeconds));

        try {
            SimpleMailMessage msg = getSimpleMailMessage(normalized, otp);
            mailSender.send(msg);

            log.info("Email OTP dispatched");

//            auditLogService.logAudit(
//                    user,
//                    ActionType.SEND_OTP,
//                    EntityNameType.EMAIL_OTP,
//                    user.getId(),
//                    null,
//                    email,
//                    "Email OTP sent"
//            );
            
        } catch (Exception e) {
            redisOtpStoreService.deleteOtp(normalized);
            throw new RuntimeException("Failed to send email OTP", e);
        }
    }

    @NotNull
    private SimpleMailMessage getSimpleMailMessage(String normalized, String otp) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(normalized);

        if (defaultFrom != null && !defaultFrom.isBlank()) {
            msg.setFrom(defaultFrom);
        }

        msg.setSubject("Your Verification Code");
        msg.setText(
                "Hi there,\n\n" +
                        "Use the verification code below:\n\n" +
                        otp + "\n\n" +
                        "This code will expire in " + (ttlSeconds / 60) + " minutes.\n"
        );
        return msg;
    }

    public boolean verifyOtp(String email, String submittedOtp) {
        String normalized = normalize(email);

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
            return true;
        }

        redisOtpStoreService.incrementAttempts(normalized);

        if (redisOtpStoreService.isMaxAttemptsReached(normalized)) {
            redisOtpStoreService.deleteOtp(normalized);
        }

        return false;
    }

    public boolean isVerified(String email) {
        return redisOtpStoreService.isVerified(normalize(email));
    }

    public void consumeVerified(String email) {
        redisOtpStoreService.consumeVerified(normalize(email));
    }

    public long getRemainingAttempts(String email) {
        return redisOtpStoreService.getRemainingAttempts(normalize(email));
    }

    public long getOtpExpirySeconds(String email) {
        return redisOtpStoreService.getOtpExpirySeconds(normalize(email));
    }
}

///  WITHOUT REDIS
//
//    public void sendOtp(String email) {
//        String normalized = normalize(email);
//
//        if (userRepository.findByEmail(normalized).isPresent()) {
//            throw new IllegalArgumentException("Email already exists");
//        }
//
//        String otp = generateOtp();
//        Instant expiresAt = Instant.now().plusSeconds(ttlSeconds);
//
//        otpStore.put(normalized, new OtpData(otp, expiresAt, 0));
//
//        try {
//            SimpleMailMessage msg = new SimpleMailMessage();
//            msg.setTo(normalized);
//
//            if (defaultFrom != null && !defaultFrom.isBlank()) {
//                msg.setFrom(defaultFrom);
//            }
//
//            msg.setSubject("Your Verification Code");
//            msg.setText(
//                    "Hi there,\n\n" +
//                            "Use the verification code below:\n\n" +
//                            otp + "\n\n" +
//                            "This code will expire in " + (ttlSeconds / 60) + " minutes.\n"
//            );
//
//            mailSender.send(msg);
//
//            log.info("OTP sent to email {}", normalized);
//        } catch (Exception e) {
//            otpStore.remove(normalized);
//            log.error("Failed to send email OTP to {} : {}", normalized, e.getMessage(), e);
//            throw new RuntimeException("Failed to send email OTP", e);
//        }
//    }
//
//    public boolean verifyOtp(String email, String submittedOtp) {
//        String normalized = normalize(email);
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
//
//    public boolean isVerified(String email) {
//        String normalized = normalize(email);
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
//    public void consumeVerified(String email) {
//        String normalized = normalize(email);
//        verifiedStore.remove(normalized);
//    }
