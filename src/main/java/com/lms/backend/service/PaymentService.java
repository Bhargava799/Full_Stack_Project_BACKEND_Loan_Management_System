package com.lms.backend.service;

import com.lms.backend.dto.PaymentDto;
import com.lms.backend.dto.RepaymentScheduleDto;
import com.lms.backend.entity.Loan;
import com.lms.backend.entity.Payment;
import com.lms.backend.entity.Payment.PaymentStatus;
import com.lms.backend.entity.RepaymentSchedule.ScheduleStatus;
import com.lms.backend.entity.Transaction.TransactionType;
import com.lms.backend.entity.User;
import com.lms.backend.exception.BusinessException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.DtoMapper;
import com.lms.backend.repository.LoanRepository;
import com.lms.backend.repository.PaymentRepository;
import com.lms.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final PaymentRepository paymentRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final RepaymentScheduleService scheduleService;
    private final TransactionService transactionService;
    private final DtoMapper dtoMapper;

    @Autowired
    public PaymentService(
            PaymentRepository paymentRepository,
            LoanRepository loanRepository,
            UserRepository userRepository,
            RepaymentScheduleService scheduleService,
            TransactionService transactionService,
            DtoMapper dtoMapper
    ) {
        this.paymentRepository = paymentRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.scheduleService = scheduleService;
        this.transactionService = transactionService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public PaymentDto processPayment(Long loanId, PaymentDto paymentDto, String userEmail) {
        log.info("Processing payment for Loan ID: {} by user: {}", loanId, userEmail);
        
        // Hardening: Atomic lookup with Pessimistic Locking
        Loan loan = loanRepository.findByIdWithLock(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (loan.getStatus() != Loan.LoanStatus.ACTIVE) {
            throw new BusinessException("Payments can only be made for ACTIVE loans. Current status: " + loan.getStatus());
        }

        User borrower = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userEmail));

        // Hardening: Ownership Check
        if (!loan.getBorrower().getId().equals(borrower.getId())) {
            log.error("Security Breach: User {} attempted to pay for a loan (ID: {}) belonging to user ID: {}", 
                    userEmail, loanId, loan.getBorrower().getId());
            throw new org.springframework.security.access.AccessDeniedException("Unauthorized Access: You can only make payments for your own loans.");
        }

        // Hardening: Overpayment Guard
        BigDecimal remainingBalance = calculateRemainingBalance(loanId);
        if (paymentDto.getAmount().compareTo(remainingBalance) > 0) {
            log.warn("User {} attempted an overpayment of {} on a remaining balance of {}", 
                    userEmail, paymentDto.getAmount(), remainingBalance);
            throw new BusinessException("Overpayment Refused: Your payment amount exceeds the remaining balance of " + remainingBalance);
        }

        Payment payment = Payment.builder()
                .loan(loan)
                .amount(paymentDto.getAmount())
                .status(PaymentStatus.PAID)
                .paymentDate(LocalDateTime.now())
                .dueDate(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        scheduleService.updateScheduleOnPayment(loanId);
        transactionService.logTransaction(borrower.getId(), TransactionType.PAYMENT_MADE, paymentDto.getAmount());

        checkAndCloseLoan(loan);

        log.info("Payment of {} for Loan ID: {} processed successfully.", paymentDto.getAmount(), loanId);
        return dtoMapper.toPaymentDto(savedPayment);
    }

    private BigDecimal calculateRemainingBalance(Long loanId) {
        return scheduleService.getScheduleByLoan(loanId)
                .stream()
                .filter(s -> s.getStatus() != ScheduleStatus.PAID)
                .map(RepaymentScheduleDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    private void checkAndCloseLoan(Loan loan) {
        boolean allSchedulesPaid = scheduleService.getScheduleByLoan(loan.getId())
                .stream()
                .allMatch(s -> s.getStatus() == ScheduleStatus.PAID);

        if (allSchedulesPaid) {
            log.info("All installments paid for Loan ID: {}. Closing loan.", loan.getId());
            loan.setStatus(Loan.LoanStatus.CLOSED);
            loanRepository.save(loan);
        }
    }

    public Page<PaymentDto> getPaymentsByLoan(Long loanId, String email, Pageable pageable) {
        return paymentRepository.findByLoanId(loanId, pageable)
                .map(dtoMapper::toPaymentDto);
    }
}
