package com.bank.digital.transaction.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("TransactionService Tests")
class TransactionServiceTests {

    @Autowired
    private TransactionService transactionService;

    @Test
    @DisplayName("Test processPayment returns true")
    void testProcessPaymentReturnsTrue() {
        // Given
        String accountNumber = "ACC123456";
        double amount = 1000.0;

        // When
        boolean result = transactionService.processPayment(accountNumber, amount);

        // Then
        assertTrue(result, "processPayment should return true");
    }

    @Test
    @DisplayName("Test processPayment with different account numbers")
    void testProcessPaymentWithDifferentAccounts() {
        // Test multiple accounts
        String[] accounts = {"ACC001", "ACC002", "ACC003"};
        
        for (String account : accounts) {
            boolean result = transactionService.processPayment(account, 500.0);
            assertTrue(result, "processPayment should return true for account: " + account);
        }
    }

    @Test
    @DisplayName("Test processPayment with different amounts")
    void testProcessPaymentWithDifferentAmounts() {
        // Test with various amounts
        double[] amounts = {100.0, 1000.0, 50000.0, 0.01};
        
        for (double amount : amounts) {
            boolean result = transactionService.processPayment("ACC123", amount);
            assertTrue(result, "processPayment should return true for amount: " + amount);
        }
    }

    @Test
    @DisplayName("Test processPayment execution time (should take ~150ms)")
    void testProcessPaymentExecutionTime() {
        // Given
        String accountNumber = "ACC123456";
        double amount = 1000.0;

        // When
        long startTime = System.currentTimeMillis();
        boolean result = transactionService.processPayment(accountNumber, amount);
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        // Then
        assertTrue(result, "processPayment should return true");
        assertTrue(executionTime >= 150, "Execution time should be at least 150ms");
        assertTrue(executionTime < 1000, "Execution time should not exceed 1 second");
    }

    @Test
    @DisplayName("Test processPayment with null account number")
    void testProcessPaymentWithNullAccount() {
        // This test checks how the service handles edge cases
        // Currently it should still work but print null
        boolean result = transactionService.processPayment(null, 1000.0);
        assertTrue(result, "processPayment should still return true with null account");
    }

    @Test
    @DisplayName("Test processPayment with zero amount")
    void testProcessPaymentWithZeroAmount() {
        String accountNumber = "ACC123456";
        double amount = 0.0;

        boolean result = transactionService.processPayment(accountNumber, amount);
        assertTrue(result, "processPayment should return true with zero amount");
    }

    @Test
    @DisplayName("Test processPayment with negative amount")
    void testProcessPaymentWithNegativeAmount() {
        String accountNumber = "ACC123456";
        double amount = -100.0;

        boolean result = transactionService.processPayment(accountNumber, amount);
        assertTrue(result, "processPayment should return true with negative amount");
    }

    @Test
    @DisplayName("Test processPayment with very large amount")
    void testProcessPaymentWithLargeAmount() {
        String accountNumber = "ACC123456";
        double amount = Double.MAX_VALUE;

        boolean result = transactionService.processPayment(accountNumber, amount);
        assertTrue(result, "processPayment should return true with large amount");
    }

    @Test
    @DisplayName("Test multiple concurrent calls to processPayment")
    void testMultipleConcurrentCalls() throws InterruptedException {
        // Test that service can handle multiple calls
        Thread[] threads = new Thread[5];
        boolean[] results = new boolean[5];

        for (int i = 0; i < 5; i++) {
            int index = i;
            threads[i] = new Thread(() -> results[index] = transactionService.processPayment("ACC" + index, 1000.0 * (index + 1)));
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Verify all results are true
        for (int i = 0; i < results.length; i++) {
            assertTrue(results[i], "Transaction " + i + " should succeed");
        }
    }
}

