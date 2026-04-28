package com.lms.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private Loan loan;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column // Date when actual payment was made
    private LocalDateTime paymentDate;

    @Column(nullable = false)
    private LocalDateTime dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    // Constructors
    public Payment() {}

    public Payment(Long id, Loan loan, BigDecimal amount, LocalDateTime paymentDate, LocalDateTime dueDate, PaymentStatus status) {
        this.id = id;
        this.loan = loan;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    // Builder Replacement
    public static PaymentBuilder builder() {
        return new PaymentBuilder();
    }

    public static class PaymentBuilder {
        private Long id;
        private Loan loan;
        private BigDecimal amount;
        private LocalDateTime paymentDate;
        private LocalDateTime dueDate;
        private PaymentStatus status;

        public PaymentBuilder id(Long id) { this.id = id; return this; }
        public PaymentBuilder loan(Loan loan) { this.loan = loan; return this; }
        public PaymentBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public PaymentBuilder paymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; return this; }
        public PaymentBuilder dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public PaymentBuilder status(PaymentStatus status) { this.status = status; return this; }

        public Payment build() {
            return new Payment(id, loan, amount, paymentDate, dueDate, status);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Loan getLoan() { return loan; }
    public void setLoan(Loan loan) { this.loan = loan; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public enum PaymentStatus {
        PAID, PENDING, OVERDUE
    }
}
