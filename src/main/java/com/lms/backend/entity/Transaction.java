package com.lms.backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions", indexes = {
    @Index(name = "idx_transaction_user_id", columnList = "userId"),
    @Index(name = "idx_transaction_timestamp", columnList = "timestamp")
})
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private BigDecimal amount;

    @CreationTimestamp
    private LocalDateTime timestamp;

    // Constructors
    public Transaction() {}

    public Transaction(Long id, Long userId, TransactionType type, BigDecimal amount) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
    }

    // Builder Replacement
    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private Long id;
        private Long userId;
        private TransactionType type;
        private BigDecimal amount;

        public TransactionBuilder id(Long id) { this.id = id; return this; }
        public TransactionBuilder userId(Long userId) { this.userId = userId; return this; }
        public TransactionBuilder type(TransactionType type) { this.type = type; return this; }
        public TransactionBuilder amount(BigDecimal amount) { this.amount = amount; return this; }

        public Transaction build() {
            return new Transaction(id, userId, type, amount);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public enum TransactionType {
        LOAN_CREATED, PAYMENT_MADE, LOAN_APPROVED, LOAN_REJECTED, LOAN_DISBURSED
    }
}
