package com.demo.service.otp;

/**
 * Abstraction for sending OTP. Implement with logging for dev, SMS/email for production.
 */
public interface OtpSender {

    /**
     * Send OTP to the user (e.g. log for dev, SMS/email for prod).
     *
     * @param accountNumber account identifier
     * @param destination   phone number or email depending on implementation
     * @param otp           the one-time password
     */
    void sendOtp(String accountNumber, String destination, String otp);
}
