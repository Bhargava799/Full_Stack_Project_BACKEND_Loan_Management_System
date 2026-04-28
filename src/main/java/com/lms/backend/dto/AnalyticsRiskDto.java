package com.lms.backend.dto;

public class AnalyticsRiskDto {
    private Double defaultRate; // %
    private Long totalOverdueLoans;
    private String riskLevel; // LOW, MEDIUM, HIGH

    // Constructors
    public AnalyticsRiskDto() {}

    public AnalyticsRiskDto(Double defaultRate, Long totalOverdueLoans, String riskLevel) {
        this.defaultRate = defaultRate;
        this.totalOverdueLoans = totalOverdueLoans;
        this.riskLevel = riskLevel;
    }

    // Builder Replacement
    public static AnalyticsRiskDtoBuilder builder() {
        return new AnalyticsRiskDtoBuilder();
    }

    public static class AnalyticsRiskDtoBuilder {
        private Double defaultRate;
        private Long totalOverdueLoans;
        private String riskLevel;

        public AnalyticsRiskDtoBuilder defaultRate(Double defaultRate) { this.defaultRate = defaultRate; return this; }
        public AnalyticsRiskDtoBuilder totalOverdueLoans(Long totalOverdueLoans) { this.totalOverdueLoans = totalOverdueLoans; return this; }
        public AnalyticsRiskDtoBuilder riskLevel(String riskLevel) { this.riskLevel = riskLevel; return this; }

        public AnalyticsRiskDto build() {
            return new AnalyticsRiskDto(defaultRate, totalOverdueLoans, riskLevel);
        }
    }

    // Getters and Setters
    public Double getDefaultRate() { return defaultRate; }
    public void setDefaultRate(Double defaultRate) { this.defaultRate = defaultRate; }
    public Long getTotalOverdueLoans() { return totalOverdueLoans; }
    public void setTotalOverdueLoans(Long totalOverdueLoans) { this.totalOverdueLoans = totalOverdueLoans; }
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
}
