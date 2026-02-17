package com.demo.controller;

import com.demo.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.demo.service.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin
public class TransactionController {

    @Autowired
    private TransactionService service;

    @PostMapping
    public Transaction makePayment(@RequestBody Transaction transaction) {
        return service.processPayment(transaction);
    }

    @GetMapping
    public List<Transaction> getAllPayments() {
        return service.getAllTransactions();
    }
}