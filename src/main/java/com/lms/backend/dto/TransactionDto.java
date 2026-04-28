package com.lms.backend.dto;

import com.lms.backend.entity.Transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionDto {
    private Long id;
    private Long userId;
    private TransactionType type;
    private BigDecimal amount;
    private LocalDateTime timestamp;

    // Constructors
    public TransactionDto() {}

    public TransactionDto(Long id, Long userId, TransactionType type, BigDecimal amount, LocalDateTime timestamp) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    // Builder Replacement
    public static TransactionDtoBuilder builder() {
        return new TransactionDtoBuilder();
    }

    public static class TransactionDtoBuilder {
        private Long id;
        private Long userId;
        private TransactionType type;
        private BigDecimal amount;
        private LocalDateTime timestamp;

        public TransactionDtoBuilder id(Long id) { this.id = id; return this; }
        public TransactionDtoBuilder userId(Long userId) { this.userId = userId; return this; }
        public TransactionDtoBuilder type(TransactionType type) { this.type = type; return this; }
        public TransactionDtoBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public TransactionDtoBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public TransactionDto build() {
            return new TransactionDto(id, userId, type, amount, timestamp);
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
}
