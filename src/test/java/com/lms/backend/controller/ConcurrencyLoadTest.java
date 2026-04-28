package com.lms.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.backend.dto.*;
import com.lms.backend.entity.User;
import com.lms.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class ConcurrencyLoadTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private LoanRepository loanRepository;
    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private RepaymentScheduleRepository scheduleRepository;

    private String borrowerToken;
    private Long loanId;

    @BeforeEach
    void setupData() throws Exception {
        scheduleRepository.deleteAll();
        paymentRepository.deleteAll();
        transactionRepository.deleteAll();
        loanRepository.deleteAll();
        userRepository.deleteAll();

        // 1. Setup Borrower & Lender
        RegisterRequest borrowerReg = RegisterRequest.builder()
                .name("Stress Borrower")
                .email("stress@lms.com")
                .password("password123")
                .role(User.Role.BORROWER)
                .build();
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(borrowerReg)));

        RegisterRequest lenderReg = RegisterRequest.builder()
                .name("Stress Lender")
                .email("lender@lms.com")
                .password("password123")
                .role(User.Role.LENDER)
                .build();
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(lenderReg)));

        borrowerToken = loginAndGetToken("stress@lms.com", "password123");
        String lenderToken = loginAndGetToken("lender@lms.com", "password123");

        // 2. Create & Activate Loan
        LoanDto loanApp = LoanDto.builder()
                .amount(new BigDecimal("1000"))
                .interestRate(new BigDecimal("10"))
                .durationMonths(10)
                .build();
        MvcResult res = mockMvc.perform(post("/api/loans/apply")
                .header("Authorization", "Bearer " + borrowerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loanApp)))
                .andReturn();
        loanId = objectMapper.readValue(res.getResponse().getContentAsString(), LoanDto.class).getId();

        mockMvc.perform(put("/api/loans/" + loanId + "/approve")
                .header("Authorization", "Bearer " + lenderToken));
        mockMvc.perform(put("/api/loans/" + loanId + "/disburse")
                .header("Authorization", "Bearer " + lenderToken));
    }

    @Test
    void testConcurrentPayments_DataIntegrity() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        BigDecimal paymentAmount = new BigDecimal("110.00"); // Monthly EMI

        for (int i = 0; i < threadCount; i++) {
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    PaymentDto pay = PaymentDto.builder().amount(paymentAmount).build();
                    mockMvc.perform(post("/api/payments/pay?loanId=" + loanId)
                            .header("Authorization", "Bearer " + borrowerToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(pay)));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }, executor));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();

        // Verify that exactly 'threadCount' payments were successfully processed and matched to schedules
        long paidSchedules = scheduleRepository.findByLoanId(loanId).stream()
                .filter(s -> s.getStatus() == com.lms.backend.entity.RepaymentSchedule.ScheduleStatus.PAID)
                .count();

        assertEquals(threadCount, (int) paidSchedules, "Five payments should have marked exactly five schedules as PAID");
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        AuthRequest login = AuthRequest.builder().email(email).password(password).build();
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class).getToken();
    }
}
