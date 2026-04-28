package com.lms.backend.dto;

import java.math.BigDecimal;

public class AnalyticsSummaryDto {
    private Long totalLoansIssued;
    private Long activeLoans;
    private Long closedLoans;
    private BigDecimal totalInterestRevenue;

    // Constructors
    public AnalyticsSummaryDto() {}

    public AnalyticsSummaryDto(Long totalLoansIssued, Long activeLoans, Long closedLoans, BigDecimal totalInterestRevenue) {
        this.totalLoansIssued = totalLoansIssued;
        this.activeLoans = activeLoans;
        this.closedLoans = closedLoans;
        this.totalInterestRevenue = totalInterestRevenue;
    }

    // Builder Replacement
    public static AnalyticsSummaryDtoBuilder builder() {
        return new AnalyticsSummaryDtoBuilder();
    }

    public static class AnalyticsSummaryDtoBuilder {
        private Long totalLoansIssued;
        private Long activeLoans;
        private Long closedLoans;
        private BigDecimal totalInterestRevenue;

        public AnalyticsSummaryDtoBuilder totalLoansIssued(Long totalLoansIssued) { this.totalLoansIssued = totalLoansIssued; return this; }
        public AnalyticsSummaryDtoBuilder activeLoans(Long activeLoans) { this.activeLoans = activeLoans; return this; }
        public AnalyticsSummaryDtoBuilder closedLoans(Long closedLoans) { this.closedLoans = closedLoans; return this; }
        public AnalyticsSummaryDtoBuilder totalInterestRevenue(BigDecimal totalInterestRevenue) { this.totalInterestRevenue = totalInterestRevenue; return this; }

        public AnalyticsSummaryDto build() {
            return new AnalyticsSummaryDto(totalLoansIssued, activeLoans, closedLoans, totalInterestRevenue);
        }
    }

    // Getters and Setters
    public Long getTotalLoansIssued() { return totalLoansIssued; }
    public void setTotalLoansIssued(Long totalLoansIssued) { this.totalLoansIssued = totalLoansIssued; }
    public Long getActiveLoans() { return activeLoans; }
    public void setActiveLoans(Long activeLoans) { this.activeLoans = activeLoans; }
    public Long getClosedLoans() { return closedLoans; }
    public void setClosedLoans(Long closedLoans) { this.closedLoans = closedLoans; }
    public BigDecimal getTotalInterestRevenue() { return totalInterestRevenue; }
    public void setTotalInterestRevenue(BigDecimal totalInterestRevenue) { this.totalInterestRevenue = totalInterestRevenue; }
}
