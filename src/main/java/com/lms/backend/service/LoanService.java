package com.lms.backend.service;

import com.lms.backend.dto.LoanDto;
import com.lms.backend.entity.Loan;
import com.lms.backend.entity.Loan.LoanStatus;
import com.lms.backend.entity.Transaction.TransactionType;
import com.lms.backend.entity.User;
import com.lms.backend.exception.BusinessException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.DtoMapper;
import com.lms.backend.repository.LoanRepository;
import com.lms.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final RepaymentScheduleService scheduleService;
    private final TransactionService transactionService;
    private final DtoMapper dtoMapper;

    @Autowired
    public LoanService(
            LoanRepository loanRepository,
            UserRepository userRepository,
            RepaymentScheduleService scheduleService,
            TransactionService transactionService,
            DtoMapper dtoMapper
    ) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.scheduleService = scheduleService;
        this.transactionService = transactionService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public LoanDto applyForLoan(LoanDto loanDto, String borrowerEmail) {
        log.info("Processing loan application for user: {}", borrowerEmail);
        User borrower = userRepository.findByEmail(borrowerEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", borrowerEmail));

        // Hardening: Prevent duplicate PENDING loan applications
        boolean hasPendingLoan = loanRepository.findAll().stream()
                .anyMatch(l -> l.getBorrower().getId().equals(borrower.getId()) && l.getStatus() == LoanStatus.PENDING);
        
        if (hasPendingLoan) {
            log.warn("User {} attempted to apply for a new loan while already having a PENDING application.", borrowerEmail);
            throw new BusinessException("You already have a PENDING loan application. Please wait for its approval or rejection.");
        }

        Loan loan = Loan.builder()
                .borrower(borrower)
                .amount(loanDto.getAmount())
                .interestRate(loanDto.getInterestRate())
                .durationMonths(loanDto.getDurationMonths())
                .status(LoanStatus.PENDING)
                .build();

        Loan savedLoan = loanRepository.save(loan);
        transactionService.logTransaction(borrower.getId(), TransactionType.LOAN_CREATED, loan.getAmount());
        
        log.info("Loan application created with ID: {}", savedLoan.getId());
        return dtoMapper.toLoanDto(savedLoan);
    }

    @Transactional
    public LoanDto approveLoan(Long loanId, String lenderEmail) {
        log.info("Lender {} is approving loan ID: {}", lenderEmail, loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BusinessException("Only PENDING loans can be approved. Current status: " + loan.getStatus());
        }

        User lender = userRepository.findByEmail(lenderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", lenderEmail));

        // Hardening: Prevent self-lending (Borrower cannot be the Lender)
        if (loan.getBorrower().getId().equals(lender.getId())) {
            log.error("Security Breach: User {} attempted to approve their own loan application ID: {}", lenderEmail, loanId);
            throw new BusinessException("Conflict of Interest: You cannot approve your own loan application.");
        }

        loan.setLender(lender);
        loan.setStatus(LoanStatus.APPROVED);

        Loan updatedLoan = loanRepository.save(loan);
        scheduleService.generateSchedule(updatedLoan);
        transactionService.logTransaction(lender.getId(), TransactionType.LOAN_APPROVED, loan.getAmount());
        
        log.info("Loan ID: {} approved successfully.", loanId);
        return dtoMapper.toLoanDto(updatedLoan);
    }

    @Transactional
    public LoanDto disburseLoan(Long loanId, String lenderEmail) {
        log.info("User {} is disbursing loan ID: {}", lenderEmail, loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new BusinessException("Only APPROVED loans can be disbursed. Current status: " + loan.getStatus());
        }

        User requester = userRepository.findByEmail(lenderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", lenderEmail));

        // Hardening: Tighten disbursement security (Lender only)
        if (!loan.getLender().getId().equals(requester.getId()) && requester.getRole() != User.Role.ADMIN) {
            log.warn("Unauthorized attempt to disburse loan ID: {} by user: {}", loanId, lenderEmail);
            throw new org.springframework.security.access.AccessDeniedException("Only the assigned lender or an admin can disburse funds.");
        }

        loan.setStatus(LoanStatus.ACTIVE);
        Loan updatedLoan = loanRepository.save(loan);
        transactionService.logTransaction(requester.getId(), TransactionType.LOAN_DISBURSED, loan.getAmount());

        log.info("Loan ID: {} disbursed and marked as ACTIVE.", loanId);
        return dtoMapper.toLoanDto(updatedLoan);
    }

    @Transactional
    public LoanDto rejectLoan(Long loanId, String lenderEmail) {
        log.info("Lender {} is rejecting loan ID: {}", lenderEmail, loanId);
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", loanId));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BusinessException("Only PENDING loans can be rejected.");
        }

        User lender = userRepository.findByEmail(lenderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", lenderEmail));

        loan.setLender(lender);
        loan.setStatus(LoanStatus.REJECTED);

        Loan updatedLoan = loanRepository.save(loan);
        transactionService.logTransaction(lender.getId(), TransactionType.LOAN_REJECTED, loan.getAmount());
        
        log.info("Loan ID: {} rejected successfully.", loanId);
        return dtoMapper.toLoanDto(updatedLoan);
    }

    public LoanDto getLoanById(Long id, String email) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", "id", id));
        return dtoMapper.toLoanDto(loan);
    }

    public Page<LoanDto> getLoansByUserId(Long userId, String email, Pageable pageable) {
        return loanRepository.findByBorrowerId(userId, pageable)
                .map(dtoMapper::toLoanDto);
    }

    public Page<LoanDto> getAllLoans(Pageable pageable) {
        return loanRepository.findAll(pageable)
                .map(dtoMapper::toLoanDto);
    }
}
