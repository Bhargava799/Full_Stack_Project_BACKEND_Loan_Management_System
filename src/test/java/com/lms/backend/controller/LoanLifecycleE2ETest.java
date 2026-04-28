package com.lms.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.backend.dto.*;
import com.lms.backend.entity.Loan.LoanStatus;
import com.lms.backend.entity.User.Role;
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
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
public class LoanLifecycleE2ETest {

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

    @BeforeEach
    void cleanDb() {
        scheduleRepository.deleteAll();
        paymentRepository.deleteAll();
        transactionRepository.deleteAll();
        loanRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @Transactional
    void fullLoanLifecycleSimulation() throws Exception {
        // 1. Register Borrower
        RegisterRequest borrowerReg = RegisterRequest.builder()
                .name("Borrower One")
                .email("borrower@lms.com")
                .password("password123")
                .role(Role.BORROWER)
                .build();
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(borrowerReg)))
                .andExpect(status().isOk());

        // 2. Register Lender
        RegisterRequest lenderReg = RegisterRequest.builder()
                .name("Lender One")
                .email("lender@lms.com")
                .password("password123")
                .role(Role.LENDER)
                .build();
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(lenderReg)))
                .andExpect(status().isOk());

        // 3. Login Borrower & Apply
        String borrowerToken = loginAndGetToken("borrower@lms.com", "password123");
        
        LoanDto loanApp = LoanDto.builder()
                .amount(new BigDecimal("1200"))
                .interestRate(new BigDecimal("10"))
                .durationMonths(12)
                .build();
        
        MvcResult loanResult = mockMvc.perform(post("/api/loans/apply")
                .header("Authorization", "Bearer " + borrowerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loanApp)))
                .andExpect(status().isCreated())
                .andReturn();
        
        Long loanId = objectMapper.readValue(loanResult.getResponse().getContentAsString(), LoanDto.class).getId();

        // 4. Login Lender & Approve & Disburse
        String lenderToken = loginAndGetToken("lender@lms.com", "password123");
        
        mockMvc.perform(put("/api/loans/" + loanId + "/approve")
                .header("Authorization", "Bearer " + lenderToken))
                .andExpect(status().isOk());
        
        mockMvc.perform(put("/api/loans/" + loanId + "/disburse")
                .header("Authorization", "Bearer " + lenderToken))
                .andExpect(status().isOk());

        // 5. Borrower Makes Payments (Full repayment simulation)
        // Total = 1200 + (1200 * 10 * 12 / 1200) = 1320. Monthly = 110.
        BigDecimal monthlyEmi = new BigDecimal("110.00");
        
        for (int i = 0; i < 12; i++) {
            PaymentDto pay = PaymentDto.builder().amount(monthlyEmi).build();
            mockMvc.perform(post("/api/payments/pay?loanId=" + loanId)
                    .header("Authorization", "Bearer " + borrowerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(pay)))
                    .andExpect(status().isOk());
        }

        // 6. Verify Final Status
        MvcResult finalLoanResult = mockMvc.perform(get("/api/loans/" + loanId)
                .header("Authorization", "Bearer " + borrowerToken))
                .andExpect(status().isOk())
                .andReturn();
        
        LoanDto finalLoan = objectMapper.readValue(finalLoanResult.getResponse().getContentAsString(), LoanDto.class);
        assertEquals(LoanStatus.CLOSED, finalLoan.getStatus());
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
