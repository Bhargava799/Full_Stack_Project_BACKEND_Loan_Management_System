package com.lms.backend.service;

import com.lms.backend.dto.LoanDto;
import com.lms.backend.entity.Loan;
import com.lms.backend.entity.Loan.LoanStatus;
import com.lms.backend.entity.User;
import com.lms.backend.exception.BusinessException;
import com.lms.backend.mapper.DtoMapper;
import com.lms.backend.repository.LoanRepository;
import com.lms.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RepaymentScheduleService scheduleService;
    @Mock
    private TransactionService transactionService;
    @Mock
    private DtoMapper dtoMapper;

    @InjectMocks
    private LoanService loanService;

    private User borrower;
    private User lender;
    private Loan loan;
    private LoanDto loanDto;

    @BeforeEach
    void setUp() {
        borrower = User.builder().id(1L).email("borrower@example.com").role(User.Role.BORROWER).build();
        lender = User.builder().id(2L).email("lender@example.com").role(User.Role.LENDER).build();
        loan = Loan.builder().id(1L).borrower(borrower).amount(new BigDecimal("1000")).status(LoanStatus.PENDING).build();
        loanDto = LoanDto.builder().amount(new BigDecimal("1000")).durationMonths(12).interestRate(new BigDecimal("10")).build();
    }

    @Test
    void applyForLoan_Success() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(borrower));
        when(loanRepository.findAll()).thenReturn(Collections.emptyList());
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);
        when(dtoMapper.toLoanDto(any(Loan.class))).thenReturn(new LoanDto());

        LoanDto result = loanService.applyForLoan(loanDto, "borrower@example.com");

        assertNotNull(result);
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void applyForLoan_DuplicatePending_ThrowsException() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(borrower));
        when(loanRepository.findAll()).thenReturn(Collections.singletonList(loan));

        assertThrows(BusinessException.class, () -> loanService.applyForLoan(loanDto, "borrower@example.com"));
    }

    @Test
    void approveLoan_Success() {
        when(loanRepository.findById(anyLong())).thenReturn(Optional.of(loan));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(lender));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);
        when(dtoMapper.toLoanDto(any(Loan.class))).thenReturn(new LoanDto());

        LoanDto result = loanService.approveLoan(1L, "lender@example.com");

        assertNotNull(result);
        assertEquals(LoanStatus.APPROVED, loan.getStatus());
    }

    @Test
    void approveLoan_SelfLending_ThrowsException() {
        when(loanRepository.findById(anyLong())).thenReturn(Optional.of(loan));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(borrower)); // Approver is the borrower

        assertThrows(BusinessException.class, () -> loanService.approveLoan(1L, "borrower@example.com"));
    }

    @Test
    void disburseLoan_Success() {
        loan.setStatus(LoanStatus.APPROVED);
        loan.setLender(lender);
        when(loanRepository.findById(anyLong())).thenReturn(Optional.of(loan));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(lender));
        when(loanRepository.save(any(Loan.class))).thenReturn(loan);
        when(dtoMapper.toLoanDto(any(Loan.class))).thenReturn(new LoanDto());

        LoanDto result = loanService.disburseLoan(1L, "lender@example.com");

        assertNotNull(result);
        assertEquals(LoanStatus.ACTIVE, loan.getStatus());
    }
}
