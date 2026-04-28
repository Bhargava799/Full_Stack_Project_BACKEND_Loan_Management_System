package com.lms.backend.dto;

import com.lms.backend.entity.Payment.PaymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDto {
    private Long id;
    private Long loanId;

    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "1.00", message = "Minimum payment amount is 1.00")
    private BigDecimal amount;

    private LocalDateTime paymentDate;
    private LocalDateTime dueDate;
    private PaymentStatus status;

    // Constructors
    public PaymentDto() {}

    public PaymentDto(Long id, Long loanId, BigDecimal amount, LocalDateTime paymentDate, LocalDateTime dueDate, PaymentStatus status) {
        this.id = id;
        this.loanId = loanId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    // Builder Replacement
    public static PaymentDtoBuilder builder() {
        return new PaymentDtoBuilder();
    }

    public static class PaymentDtoBuilder {
        private Long id;
        private Long loanId;
        private BigDecimal amount;
        private LocalDateTime paymentDate;
        private LocalDateTime dueDate;
        private PaymentStatus status;

        public PaymentDtoBuilder id(Long id) { this.id = id; return this; }
        public PaymentDtoBuilder loanId(Long loanId) { this.loanId = loanId; return this; }
        public PaymentDtoBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public PaymentDtoBuilder paymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; return this; }
        public PaymentDtoBuilder dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public PaymentDtoBuilder status(PaymentStatus status) { this.status = status; return this; }

        public PaymentDto build() {
            return new PaymentDto(id, loanId, amount, paymentDate, dueDate, status);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }
}
