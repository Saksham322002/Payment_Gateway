package com.demo.service.otp;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

/**
 * Redis-backed OTP store.
 * <p>
 * Responsibilities:
 * - Store OTP values per account number with a time-to-live (TTL).
 * - Ensure OTPs are one-time use via getAndRemove.
 * - Provide a dev helper (getForDev) to peek at OTPs without consuming them.
 * - Optionally perform simple per-account rate limiting for OTP requests.
 */
@Component
public class OtpStore {

    /**
     * OTP validity duration. Adjust this to change how long OTPs remain valid.
     */
    private static final Duration OTP_TTL = Duration.ofMinutes(10);

    /**
     * Maximum OTP requests allowed per account within the rate-limit window.
     */
    private static final int MAX_REQUESTS_PER_WINDOW = 5;

    /**
     * Rate-limit window size. Adjust this to change how long the request counter lives.
     */
    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(1);

    private final StringRedisTemplate redisTemplate;

    public OtpStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    private String otpKey(String accountNumber) {
        return "otp:" + accountNumber;
    }

    private String requestCountKey(String accountNumber) {
        return "otp:requests:" + accountNumber;
    }

    /**
     * Store an OTP for an account with a TTL.
     */
    public void put(String accountNumber, String otp) {
        String key = otpKey(accountNumber);
        // Set OTP with TTL so it expires automatically.
        redisTemplate.opsForValue().set(key, otp, OTP_TTL);
    }

    /**
     * Get and remove the OTP for an account.
     * <p>
     * If no OTP is present (missing or expired), returns Optional.empty().
     * If present, deletes the key to enforce one-time use.
     */
    public Optional<String> getAndRemove(String accountNumber) {
        String key = otpKey(accountNumber);
        String otp = redisTemplate.opsForValue().get(key);
        if (otp == null) {
            return Optional.empty();
        }
        redisTemplate.delete(key);
        return Optional.of(otp);
    }

    /**
     * Dev-only helper to peek at the current OTP without consuming it.
     * <p>
     * Useful for testing via the /dev/otp endpoint without checking logs.
     */
    public Optional<String> getForDev(String accountNumber) {
        String key = otpKey(accountNumber);
        String otp = redisTemplate.opsForValue().get(key);
        return Optional.ofNullable(otp);
    }

    /**
     * Simple per-account rate limiting for OTP requests.
     * <p>
     * Uses a Redis counter with TTL:
     * - Key pattern: otp:requests:&lt;accountNumber&gt;
     * - Window size: RATE_LIMIT_WINDOW (e.g. 1 hour)
     * - Limit: MAX_REQUESTS_PER_WINDOW (e.g. 5)
     *
     * If the limit is exceeded, throws IllegalArgumentException.
     */
    public void assertRequestAllowed(String accountNumber) {
        String key = requestCountKey(accountNumber);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            // First request in this window: set the TTL on the counter.
            redisTemplate.expire(key, RATE_LIMIT_WINDOW);
        }
        if (count != null && count > MAX_REQUESTS_PER_WINDOW) {
            throw new IllegalArgumentException("Too many OTP requests. Please try again later.");
        }
    }
}
