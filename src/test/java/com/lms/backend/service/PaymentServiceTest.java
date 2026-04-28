package com.lms.backend.service;

import com.lms.backend.dto.PaymentDto;
import com.lms.backend.dto.RepaymentScheduleDto;
import com.lms.backend.entity.Loan;
import com.lms.backend.entity.Payment;
import com.lms.backend.entity.RepaymentSchedule.ScheduleStatus;
import com.lms.backend.entity.User;
import com.lms.backend.exception.BusinessException;
import com.lms.backend.mapper.DtoMapper;
import com.lms.backend.repository.LoanRepository;
import com.lms.backend.repository.PaymentRepository;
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
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;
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
    private PaymentService paymentService;

    private User borrower;
    private Loan loan;
    private PaymentDto paymentDto;
    private RepaymentScheduleDto scheduleDto;

    @BeforeEach
    void setUp() {
        borrower = User.builder().id(1L).email("borrower@example.com").role(User.Role.BORROWER).build();
        loan = Loan.builder().id(1L).borrower(borrower).status(Loan.LoanStatus.ACTIVE).amount(new BigDecimal("1000")).build();
        paymentDto = PaymentDto.builder().amount(new BigDecimal("200")).build();
        scheduleDto = RepaymentScheduleDto.builder().amount(new BigDecimal("1000")).status(ScheduleStatus.PENDING).build();
    }

    @Test
    void processPayment_Success() {
        when(loanRepository.findByIdWithLock(1L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(borrower));
        when(scheduleService.getScheduleByLoan(1L)).thenReturn(Collections.singletonList(scheduleDto));
        when(paymentRepository.save(any(Payment.class))).thenReturn(new Payment());
        when(dtoMapper.toPaymentDto(any(Payment.class))).thenReturn(new PaymentDto());

        PaymentDto result = paymentService.processPayment(1L, paymentDto, "borrower@example.com");

        assertNotNull(result);
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void processPayment_OwnershipBreach_ThrowsException() {
        User mallory = User.builder().id(2L).email("mallory@example.com").build();
        when(loanRepository.findByIdWithLock(1L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmail("mallory@example.com")).thenReturn(Optional.of(mallory));

        assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> 
                paymentService.processPayment(1L, paymentDto, "mallory@example.com"));
    }

    @Test
    void processPayment_Overpayment_ThrowsException() {
        paymentDto.setAmount(new BigDecimal("2000")); // Amount > balance
        when(loanRepository.findByIdWithLock(1L)).thenReturn(Optional.of(loan));
        when(userRepository.findByEmail("borrower@example.com")).thenReturn(Optional.of(borrower));
        when(scheduleService.getScheduleByLoan(1L)).thenReturn(Collections.singletonList(scheduleDto));

        assertThrows(BusinessException.class, () -> 
                paymentService.processPayment(1L, paymentDto, "borrower@example.com"));
    }

    @Test
    void processPayment_WrongStatus_ThrowsException() {
        loan.setStatus(Loan.LoanStatus.PENDING);
        when(loanRepository.findByIdWithLock(1L)).thenReturn(Optional.of(loan));

        assertThrows(BusinessException.class, () -> 
                paymentService.processPayment(1L, paymentDto, "borrower@example.com"));
    }
}
