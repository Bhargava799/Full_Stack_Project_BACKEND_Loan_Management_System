package com.lms.backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "repayment_schedules", indexes = {
    @Index(name = "idx_schedule_loan_id", columnList = "loan_id"),
    @Index(name = "idx_schedule_status", columnList = "status"),
    @Index(name = "idx_schedule_due_date", columnList = "dueDate")
})
public class RepaymentSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScheduleStatus status;

    // Constructors
    public RepaymentSchedule() {}

    public RepaymentSchedule(Long id, Loan loan, LocalDateTime dueDate, BigDecimal amount, ScheduleStatus status) {
        this.id = id;
        this.loan = loan;
        this.dueDate = dueDate;
        this.amount = amount;
        this.status = status;
    }

    // Builder Replacement
    public static RepaymentScheduleBuilder builder() {
        return new RepaymentScheduleBuilder();
    }

    public static class RepaymentScheduleBuilder {
        private Long id;
        private Loan loan;
        private LocalDateTime dueDate;
        private BigDecimal amount;
        private ScheduleStatus status;

        public RepaymentScheduleBuilder id(Long id) { this.id = id; return this; }
        public RepaymentScheduleBuilder loan(Loan loan) { this.loan = loan; return this; }
        public RepaymentScheduleBuilder dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public RepaymentScheduleBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public RepaymentScheduleBuilder status(ScheduleStatus status) { this.status = status; return this; }

        public RepaymentSchedule build() {
            return new RepaymentSchedule(id, loan, dueDate, amount, status);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public ScheduleStatus getStatus() { return status; }
    public void setStatus(ScheduleStatus status) { this.status = status; }

    public enum ScheduleStatus {
        PENDING, PAID, OVERDUE
    }
}
