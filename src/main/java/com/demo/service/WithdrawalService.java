package com.demo.service;

import com.demo.model.Transaction;
import com.demo.model.User;
import com.demo.repository.TransactionRepository;
import com.demo.repository.UserRepository;
import com.demo.service.otp.OtpSender;
import com.demo.service.otp.OtpStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class WithdrawalService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int OTP_LENGTH = 6;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private OtpStore otpStore;

    @Autowired
    private OtpSender otpSender;

    /**
     * Request OTP for withdrawal. Generates OTP, stores it in memory, and "sends" it (logs in dev).
     */
    public void requestOtp(String accountNumber, Double amount) {
        User user = userRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (user.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        // Enforce simple rate limiting per account before issuing a new OTP.
        otpStore.assertRequestAllowed(accountNumber);

        String otp = generateOtp();
        otpStore.put(accountNumber, otp);

        String destination = user.getPhoneNumber() != null ? user.getPhoneNumber() : user.getEmail() != null ? user.getEmail() : "N/A";
        otpSender.sendOtp(accountNumber, destination, otp);
    }

    /**
     * Execute withdrawal after validating OTP. Debits account and creates a WITHDRAWAL transaction.
     */
    @Transactional
    public Transaction executeWithdrawal(String accountNumber, Double amount, String otp) {
        User user = userRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        String storedOtp = otpStore.getAndRemove(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP. Please request a new one."));
        if (!storedOtp.equals(otp)) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        if (user.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        user.setBalance(user.getBalance() - amount);
        userRepository.save(user);

        Transaction tx = new Transaction();
        tx.setTransactionId(UUID.randomUUID().toString());
        tx.setAmount(amount);
        tx.setPaymentMethod("OTP_WITHDRAWAL");
        tx.setStatus("SUCCESS");
        tx.setTimestamp(LocalDateTime.now());
        tx.setAccountId(user.getId());
        tx.setType("WITHDRAWAL");
        return transactionRepository.save(tx);
    }

    private static String generateOtp() {
        StringBuilder sb = new StringBuilder(OTP_LENGTH);
        for (int i = 0; i < OTP_LENGTH; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
