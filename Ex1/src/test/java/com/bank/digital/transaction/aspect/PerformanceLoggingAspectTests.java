package com.bank.digital.transaction.aspect;

import com.bank.digital.transaction.service.TransactionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("PerformanceLoggingAspect Tests")
class PerformanceLoggingAspectTests {

    @Autowired
    private TransactionService transactionService;

    @Test
    @DisplayName("Test that PerformanceLoggingAspect is applied")
    void testPerformanceAspectIsApplied() {
        // Capture console output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // When
            boolean result = transactionService.processPayment("ACC123456", 1000.0);

            // Then
            assertTrue(result, "processPayment should return true");
            
            String output = outContent.toString();
            
            // Verify that service message is logged
            assertTrue(output.contains("SERVICE: Đang xử lý thanh toán cho tài khoản ACC123456"),
                    "Output should contain service processing message");
            
            // Verify that aspect logging is present
            assertTrue(output.contains("LOG:") && output.contains("ms"),
                    "Output should contain aspect performance log");
            
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Test performance logging shows correct execution time")
    void testPerformanceLoggingShowsCorrectTime() {
        // Capture console output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // When
            transactionService.processPayment("ACC123456", 1000.0);

            // Then
            String output = outContent.toString();
            
            // Extract the time from log output
            // Expected format: LOG: methodName chạy trong XXXms
            assertTrue(output.contains("processPayment") && output.contains("ms"),
                    "Log should show method name and execution time");
            
            // Verify execution time is >= 150ms (due to Thread.sleep(150))
            if (output.contains("LOG:")) {
                String[] lines = output.split("\n");
                for (String line : lines) {
                    if (line.contains("LOG:") && line.contains("processPayment")) {
                        // Extract the time value
                        String timeStr = line.replaceAll("[^0-9]", "");
                        if (!timeStr.isEmpty()) {
                            long time = Long.parseLong(timeStr.substring(0, Math.min(4, timeStr.length())));
                            assertTrue(time >= 150, "Logged execution time should be at least 150ms");
                        }
                    }
                }
            }
            
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    @DisplayName("Test aspect logs multiple invocations")
    void testAspectLogsMultipleInvocations() {
        // Capture console output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            // When - Call service multiple times
            transactionService.processPayment("ACC001", 100.0);
            transactionService.processPayment("ACC002", 200.0);
            transactionService.processPayment("ACC003", 300.0);

            // Then
            String output = outContent.toString();
            
            // Count how many times LOG appears (should be 3 times)
            int logCount = output.split("LOG:").length - 1;
            assertEquals(3, logCount, "Should have 3 LOG entries for 3 invocations");
            
        } finally {
            System.setOut(originalOut);
        }
    }
}

