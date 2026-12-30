package com.projects.complaintManagementSystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisOtpStoreService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${otp.max.attempts:5}")
    private int MAX_ATTEMPTS;

    private String otpKey(String identifier) {
        return "otp:" + identifier;
    }

    private String verifiedKey(String identifier) {
        return "verified:" + identifier;
    }

    private String attemptsKey(String identifier) {
        return "attempts:" + identifier;
    }

    public void saveOtp(String identifier, String otp, Duration ttl) {
        redisTemplate.opsForValue().set(otpKey(identifier), otp, ttl);
        redisTemplate.opsForValue().set(attemptsKey(identifier), "0", ttl);

    }

    public String getOtp(String identifier) {
        return redisTemplate.opsForValue().get(otpKey(identifier));
    }

    public void deleteOtp(String identifier) {
        redisTemplate.delete(otpKey(identifier));
        redisTemplate.delete(attemptsKey(identifier));
    }

    public long incrementAttempts(String identifier) {
        Long attempts = redisTemplate.opsForValue().increment(attemptsKey(identifier));
        return attempts == null ? 0 : attempts;
    }

    public void markVerified(String identifier, Duration ttl) {
        redisTemplate.opsForValue().set(verifiedKey(identifier), "true", ttl);
    }

    public boolean isVerified(String identifier) {
        String value = redisTemplate.opsForValue().get(verifiedKey(identifier));
        return "true".equalsIgnoreCase(value);
    }

    public void consumeVerified(String identifier) {
        redisTemplate.delete(verifiedKey(identifier));
    }

    public boolean otpMatches(String identifier, String submittedOtp) {
        String stored = getOtp(identifier);
        return stored != null && stored.equals(submittedOtp);
    }


    public long getAttempts(String identifier) {

        String value = redisTemplate.opsForValue()
                .get(attemptsKey(identifier));

        return value == null ? 0 : Long.parseLong(value);
    }

    public long getRemainingAttempts(String identifier) {

        long usedAttempts = getAttempts(identifier);

        return Math.max(0, MAX_ATTEMPTS - usedAttempts);
    }

    public boolean isMaxAttemptsReached(String identifier) {

        return getAttempts(identifier) >= MAX_ATTEMPTS;
    }

    public long getOtpExpirySeconds(String identifier) {

        return redisTemplate.getExpire(
                otpKey(identifier)
        );
    }

    public boolean otpExists(String identifier) {

        return redisTemplate.hasKey(
                otpKey(identifier)
        );
    }

    public boolean isOtpExpired(String identifier) {

        return getOtp(identifier) == null;
    }

    public void resetAttempts(String identifier) {

        redisTemplate.delete(attemptsKey(identifier));
    }

    public void printOtpDebugInfo(String identifier) {
        // Intentionally disabled to avoid printing sensitive OTP codes or PII.
    }

    public boolean verifyOtp(String identifier, String submittedOtp) {

        if (isMaxAttemptsReached(identifier)) {
            throw new RuntimeException("Too many attempts");
        }

        if (otpMatches(identifier, submittedOtp)) {

            markVerified(identifier, Duration.ofMinutes(10));

            deleteOtp(identifier);

            return true;
        }

        incrementAttempts(identifier);

        return false;
    }

}