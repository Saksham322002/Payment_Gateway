package com.demo.service.otp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingOtpSender implements OtpSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingOtpSender.class);

    @Override
    public void sendOtp(String accountNumber, String destination, String otp) {
        log.info("OTP for account {} (destination: {}): {}", accountNumber, destination, otp);
    }
}
