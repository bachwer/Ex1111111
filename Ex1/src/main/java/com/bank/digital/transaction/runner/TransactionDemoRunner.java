package com.bank.digital.transaction.runner;

import com.bank.digital.transaction.service.TransactionService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Demo CommandLineRunner để test TransactionService
 * Chạy khi ứng dụng khởi động
 */
@Component
public class TransactionDemoRunner implements CommandLineRunner {

    private final TransactionService transactionService;

    public TransactionDemoRunner(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @Override
    public void run(String... args) {
        System.out.println("\n========== DEMO: TransactionService ==========\n");

        // Demo 1: Giao dịch đơn giản
        System.out.println("--- Demo 1: Giao dịch đơn giản ---");
        boolean result1 = transactionService.processPayment("ACC001", 1000.0);
        System.out.println("Kết quả: " + result1);

        System.out.println("\n--- Demo 2: Giao dịch lớn ---");
        boolean result2 = transactionService.processPayment("ACC002", 50000.0);
        System.out.println("Kết quả: " + result2);

        System.out.println("\n--- Demo 3: Giao dịch nhỏ ---");
        boolean result3 = transactionService.processPayment("ACC003", 10.5);
        System.out.println("Kết quả: " + result3);

        System.out.println("\n--- Demo 4: Nhiều giao dịch liên tiếp ---");
        for (int i = 1; i <= 3; i++) {
            String accountNumber = String.format("ACC%03d", i);
            double amount = 1000.0 * i;
            boolean result = transactionService.processPayment(accountNumber, amount);
            System.out.println("Kết quả " + i + ": " + result);
        }

        System.out.println("\n========== HẾT DEMO ==========\n");
        
        // NOTE: Sau khi chạy xong demo, ứng dụng sẽ tiếp tục chạy
        // Ấn Ctrl+C để tắt ứng dụng
    }
}

