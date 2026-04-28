package com.lms.backend.service;

import com.lms.backend.dto.AnalyticsRiskDto;
import com.lms.backend.dto.AnalyticsSummaryDto;
import com.lms.backend.entity.Loan.LoanStatus;
import com.lms.backend.repository.LoanRepository;
import com.lms.backend.repository.RepaymentScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
public class AnalyticsService {

    private final LoanRepository loanRepository;
    private final RepaymentScheduleRepository scheduleRepository;

    @Autowired
    public AnalyticsService(LoanRepository loanRepository, RepaymentScheduleRepository scheduleRepository) {
        this.loanRepository = loanRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public AnalyticsSummaryDto getSummary() {
        List<LoanStatus> issuedStatuses = Arrays.asList(LoanStatus.APPROVED, LoanStatus.ACTIVE, LoanStatus.CLOSED);
        Long totalLoans = loanRepository.countByStatusIn(issuedStatuses);
        Long activeLoans = loanRepository.countByStatus(LoanStatus.ACTIVE);
        Long closedLoans = loanRepository.countByStatus(LoanStatus.CLOSED);
        BigDecimal totalRevenue = scheduleRepository.calculateTotalRealizedInterest();

        return AnalyticsSummaryDto.builder()
                .totalLoansIssued(totalLoans)
                .activeLoans(activeLoans)
                .closedLoans(closedLoans)
                .totalInterestRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .build();
    }

    public AnalyticsRiskDto getRiskMetrics() {
        List<LoanStatus> issuedStatuses = Arrays.asList(LoanStatus.APPROVED, LoanStatus.ACTIVE, LoanStatus.CLOSED);
        Long totalLoans = loanRepository.countByStatusIn(issuedStatuses);
        Long overdueLoans = scheduleRepository.countLoansWithOverduePayments();

        Double defaultRate = totalLoans > 0 ? (overdueLoans.doubleValue() / totalLoans.doubleValue()) * 100 : 0.0;
        
        String riskLevel = "LOW";
        if (defaultRate > 10.0) {
            riskLevel = "HIGH";
        } else if (defaultRate > 5.0) {
            riskLevel = "MEDIUM";
        }

        return AnalyticsRiskDto.builder()
                .defaultRate(defaultRate)
                .totalOverdueLoans(overdueLoans)
                .riskLevel(riskLevel)
                .build();
    }
}
