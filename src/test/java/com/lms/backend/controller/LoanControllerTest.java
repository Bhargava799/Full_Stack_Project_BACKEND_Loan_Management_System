package com.lms.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.backend.dto.LoanDto;
import com.lms.backend.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LoanService loanService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = "BORROWER")
    void applyForLoan_AsBorrower_Success() throws Exception {
        LoanDto loanDto = LoanDto.builder()
                .amount(new BigDecimal("1000"))
                .interestRate(new BigDecimal("10"))
                .durationMonths(12)
                .build();

        when(loanService.applyForLoan(any(), anyString())).thenReturn(loanDto);

        mockMvc.perform(post("/api/loans/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loanDto)))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "LENDER")
    void applyForLoan_AsLender_Forbidden() throws Exception {
        LoanDto loanDto = LoanDto.builder()
                .amount(new BigDecimal("1000"))
                .interestRate(new BigDecimal("10"))
                .durationMonths(12)
                .build();

        mockMvc.perform(post("/api/loans/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loanDto)))
                .andExpect(status().isForbidden());
    }

    @Test
    void applyForLoan_Unauthenticated_Unauthorized() throws Exception {
        LoanDto loanDto = LoanDto.builder()
                .amount(new BigDecimal("1000"))
                .interestRate(new BigDecimal("10"))
                .durationMonths(12)
                .build();

        mockMvc.perform(post("/api/loans/apply")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loanDto)))
                .andExpect(status().isUnauthorized());
    }
}
