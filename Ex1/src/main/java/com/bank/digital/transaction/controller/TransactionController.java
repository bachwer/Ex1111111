package com.bank.digital.transaction.controller;

import com.bank.digital.transaction.service.TransactionService;
import lombok.Getter;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller để test TransactionService qua HTTP
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Endpoint: POST /api/transactions/pay
     */
    @PostMapping("/pay")
    public TransactionResponse processPayment(
            @RequestParam String accountNumber,
            @RequestParam double amount) {
        
        long startTime = System.currentTimeMillis();
        boolean result = transactionService.processPayment(accountNumber, amount);
        long duration = System.currentTimeMillis() - startTime;
        
        return new TransactionResponse(
                accountNumber,
                amount,
                result,
                duration
        );
    }

    /**
     * Endpoint: GET /api/transactions/health
     * Kiểm tra service có hoạt động không
     */
    @GetMapping("/health")
    public HealthResponse health() {
        return new HealthResponse("Transaction service is running", true);
    }

    // DTO Classes
    @Getter
    public static class TransactionResponse {
        public String accountNumber;
        public double amount;
        public boolean success;
        public long executionTimeMs;

        public TransactionResponse(String accountNumber, double amount, boolean success, long executionTimeMs) {
            this.accountNumber = accountNumber;
            this.amount = amount;
            this.success = success;
            this.executionTimeMs = executionTimeMs;
        }
    }

    @Getter
    public static class HealthResponse {
        public String message;
        public boolean healthy;

        public HealthResponse(String message, boolean healthy) {
            this.message = message;
            this.healthy = healthy;
        }
    }
}

