package com.lms.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans", indexes = {
    @Index(name = "idx_loan_borrower_id", columnList = "borrower_id"),
    @Index(name = "idx_loan_status", columnList = "status")
})
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrower_id", nullable = false)
    private User borrower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lender_id")
    private User lender;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private BigDecimal interestRate;

    @Column(nullable = false)
    private Integer durationMonths;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Constructors
    public Loan() {}

    public Loan(Long id, User borrower, User lender, BigDecimal amount, BigDecimal interestRate, Integer durationMonths, LoanStatus status) {
        this.id = id;
        this.borrower = borrower;
        this.lender = lender;
        this.amount = amount;
        this.interestRate = interestRate;
        this.durationMonths = durationMonths;
        this.status = status;
    }

    // Builder Replacement
    public static LoanBuilder builder() {
        return new LoanBuilder();
    }

    public static class LoanBuilder {
        private Long id;
        private User borrower;
        private User lender;
        private BigDecimal amount;
        private BigDecimal interestRate;
        private Integer durationMonths;
        private LoanStatus status;

        public LoanBuilder id(Long id) { this.id = id; return this; }
        public LoanBuilder borrower(User borrower) { this.borrower = borrower; return this; }
        public LoanBuilder lender(User lender) { this.lender = lender; return this; }
        public LoanBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public LoanBuilder interestRate(BigDecimal interestRate) { this.interestRate = interestRate; return this; }
        public LoanBuilder durationMonths(Integer durationMonths) { this.durationMonths = durationMonths; return this; }
        public LoanBuilder status(LoanStatus status) { this.status = status; return this; }

        public Loan build() {
            return new Loan(id, borrower, lender, amount, interestRate, durationMonths, status);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getBorrower() { return borrower; }
    public void setBorrower(User borrower) { this.borrower = borrower; }
    public User getLender() { return lender; }
    public void setLender(User lender) { this.lender = lender; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getInterestRate() { return interestRate; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public Integer getDurationMonths() { return durationMonths; }
    public void setDurationMonths(Integer durationMonths) { this.durationMonths = durationMonths; }
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public enum LoanStatus {
        PENDING, APPROVED, REJECTED, ACTIVE, CLOSED
    }
}
