package com.bank.digital.transaction.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("TransactionController Tests")
class TransactionControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Test POST /api/transactions/pay endpoint")
    void testProcessPaymentEndpoint() throws Exception {
        mockMvc.perform(post("/api/transactions/pay")
                .param("accountNumber", "ACC123456")
                .param("amount", "1000.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC123456"))
                .andExpect(jsonPath("$.amount").value(1000.0))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.executionTimeMs").isNumber());
    }

    @Test
    @DisplayName("Test GET /api/transactions/health endpoint")
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/transactions/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.healthy").value(true));
    }

    @Test
    @DisplayName("Test process payment with different amounts")
    void testProcessPaymentWithDifferentAmounts() throws Exception {
        double[] amounts = {100.0, 1000.0, 50000.0};
        
        for (double amount : amounts) {
            mockMvc.perform(post("/api/transactions/pay")
                    .param("accountNumber", "ACC123")
                    .param("amount", String.valueOf(amount)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true));
        }
    }

    @Test
    @DisplayName("Test execution time is logged correctly")
    void testExecutionTimeIsLogged() throws Exception {
        mockMvc.perform(post("/api/transactions/pay")
                .param("accountNumber", "ACC123456")
                .param("amount", "1000.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executionTimeMs").isNumber())
                .andExpect(result -> {
                    long executionTime = Long.parseLong(
                            result.getResponse().getContentAsString()
                                    .split("executionTimeMs\":")[1].split("}")[0]
                    );
                    assert executionTime >= 150 : "Execution time should be >= 150ms";
                });
    }
}

