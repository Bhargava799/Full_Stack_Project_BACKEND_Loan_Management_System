package com.lms.backend.dto;

import com.lms.backend.entity.Loan.LoanStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LoanDto {

    private Long id;
    private Long borrowerId;
    private String borrowerName;
    private Long lenderId;
    private String lenderName;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "500.00", message = "Minimum loan amount is 500.00")
    @DecimalMax(value = "1000000.00", message = "Maximum loan amount is 1,000,000.00")
    private BigDecimal amount;

    @NotNull(message = "Interest rate is required")
    @DecimalMin(value = "0.01", message = "Interest rate must be at least 0.01%")
    @DecimalMax(value = "50.00", message = "Interest rate cannot exceed 50.00%")
    private BigDecimal interestRate;

    @NotNull(message = "Duration in months is required")
    @Min(value = 1, message = "Duration must be at least 1 month")
    @Max(value = 60, message = "Maximum duration is 60 months (5 years)")
    private Integer durationMonths;

    private LoanStatus status;
    private BigDecimal totalRepaid;
    private BigDecimal remainingBalance;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public LoanDto() {}

    public LoanDto(Long id, Long borrowerId, String borrowerName, Long lenderId, String lenderName, 
                   BigDecimal amount, BigDecimal interestRate, Integer durationMonths, LoanStatus status, 
                   BigDecimal totalRepaid, BigDecimal remainingBalance, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.borrowerId = borrowerId;
        this.borrowerName = borrowerName;
        this.lenderId = lenderId;
        this.lenderName = lenderName;
        this.amount = amount;
        this.interestRate = interestRate;
        this.durationMonths = durationMonths;
        this.status = status;
        this.totalRepaid = totalRepaid;
        this.remainingBalance = remainingBalance;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Builder Replacement
    public static LoanDtoBuilder builder() {
        return new LoanDtoBuilder();
    }

    public static class LoanDtoBuilder {
        private Long id;
        private Long borrowerId;
        private String borrowerName;
        private Long lenderId;
        private String lenderName;
        private BigDecimal amount;
        private BigDecimal interestRate;
        private Integer durationMonths;
        private LoanStatus status;
        private BigDecimal totalRepaid;
        private BigDecimal remainingBalance;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public LoanDtoBuilder id(Long id) { this.id = id; return this; }
        public LoanDtoBuilder borrowerId(Long borrowerId) { this.borrowerId = borrowerId; return this; }
        public LoanDtoBuilder borrowerName(String borrowerName) { this.borrowerName = borrowerName; return this; }
        public LoanDtoBuilder lenderId(Long lenderId) { this.lenderId = lenderId; return this; }
        public LoanDtoBuilder lenderName(String lenderName) { this.lenderName = lenderName; return this; }
        public LoanDtoBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public LoanDtoBuilder interestRate(BigDecimal interestRate) { this.interestRate = interestRate; return this; }
        public LoanDtoBuilder durationMonths(Integer durationMonths) { this.durationMonths = durationMonths; return this; }
        public LoanDtoBuilder status(LoanStatus status) { this.status = status; return this; }
        public LoanDtoBuilder totalRepaid(BigDecimal totalRepaid) { this.totalRepaid = totalRepaid; return this; }
        public LoanDtoBuilder remainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; return this; }
        public LoanDtoBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public LoanDtoBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public LoanDto build() {
            return new LoanDto(id, borrowerId, borrowerName, lenderId, lenderName, amount, interestRate, durationMonths, status, totalRepaid, remainingBalance, createdAt, updatedAt);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getBorrowerId() { return borrowerId; }
    public void setBorrowerId(Long borrowerId) { this.borrowerId = borrowerId; }
    public String getBorrowerName() { return borrowerName; }
    public void setBorrowerName(String borrowerName) { this.borrowerName = borrowerName; }
    public Long getLenderId() { return lenderId; }
    public void setLenderId(Long lenderId) { this.lenderId = lenderId; }
    public String getLenderName() { return lenderName; }
    public void setLenderName(String lenderName) { this.lenderName = lenderName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
    public BigDecimal getTotalRepaid() { return totalRepaid; }
    public void setTotalRepaid(BigDecimal totalRepaid) { this.totalRepaid = totalRepaid; }
    public BigDecimal getRemainingBalance() { return remainingBalance; }
    public void setRemainingBalance(BigDecimal remainingBalance) { this.remainingBalance = remainingBalance; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
