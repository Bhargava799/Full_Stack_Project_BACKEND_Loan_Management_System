package com.lms.backend.service;

import com.lms.backend.dto.RepaymentScheduleDto;
import com.lms.backend.entity.RepaymentSchedule;
import com.lms.backend.exception.BusinessException;
import com.lms.backend.repository.LoanRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DataIntegrityService {

    private static final Logger log = LoggerFactory.getLogger(DataIntegrityService.class);
    private final LoanRepository loanRepository;
    private final RepaymentScheduleService scheduleService;

    @Autowired
    public DataIntegrityService(LoanRepository loanRepository, RepaymentScheduleService scheduleService) {
        this.loanRepository = loanRepository;
        this.scheduleService = scheduleService;
    }

    /**
     * Performs a ledger audit on a specific loan to ensure financial consistency.
     * Formula: Total Scheduled == Total Paid + Current Remaining Balance
     */
    public void verifyLoanIntegrity(Long loanId) {
        loanRepository.findById(loanId)
                .orElseThrow(() -> new BusinessException("Loan not found"));

        List<RepaymentScheduleDto> schedules = scheduleService.getScheduleByLoan(loanId);
        
        BigDecimal totalScheduled = schedules.stream()
                .map(RepaymentScheduleDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = schedules.stream()
                .filter(s -> s.getStatus() == RepaymentSchedule.ScheduleStatus.PAID)
                .map(RepaymentScheduleDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingBalance = schedules.stream()
                .filter(s -> s.getStatus() != RepaymentSchedule.ScheduleStatus.PAID)
                .map(RepaymentScheduleDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        log.info("Auditing Loan ID: {}. Total Scheduled: {}, Total Paid: {}, Remaining: {}", 
                loanId, totalScheduled, totalPaid, remainingBalance);

        if (totalScheduled.compareTo(totalPaid.add(remainingBalance)) != 0) {
            log.error("LEDGER MISMATCH for Loan ID: {}. Expected: {}, Actual: {}", 
                    loanId, totalScheduled, totalPaid.add(remainingBalance));
            throw new IllegalStateException("Data Integrity Violation: Ledger mismatch detected.");
        }
        
        log.info("Loan ID: {} is financially consistent.", loanId);
    }
}
