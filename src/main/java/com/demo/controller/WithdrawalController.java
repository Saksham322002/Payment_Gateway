package com.demo.controller;

import com.demo.dto.ExecuteWithdrawalRequest;
import com.demo.dto.RequestOtpRequest;
import com.demo.model.Transaction;
import com.demo.service.WithdrawalService;
import com.demo.service.otp.OtpStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/withdrawal")
@CrossOrigin
public class WithdrawalController {

    @Autowired
    private WithdrawalService withdrawalService;

    @Autowired
    private OtpStore otpStore;

    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody RequestOtpRequest request) {
        withdrawalService.requestOtp(request.getAccountNumber(), request.getAmount());
        return ResponseEntity.ok(Map.of("message", "OTP sent. Check server logs for dev (or your phone/email in production)."));
    }

    @PostMapping("/execute")
    public Transaction executeWithdrawal(@RequestBody ExecuteWithdrawalRequest request) {
        return withdrawalService.executeWithdrawal(
                request.getAccountNumber(),
                request.getAmount(),
                request.getOtp()
        );
    }

    /**
     * Dev-only: get current OTP for an account (for testing without reading logs).
     */
    @GetMapping("/dev/otp")
    public ResponseEntity<?> getOtpForDev(@RequestParam String accountNumber) {
        Optional<String> otp = otpStore.getForDev(accountNumber);
        return otp.isPresent()
                ? ResponseEntity.ok(Map.of("otp", otp.get()))
                : ResponseEntity.ok(Map.of("message", "No valid OTP for this account. Request one first."));
    }
}
