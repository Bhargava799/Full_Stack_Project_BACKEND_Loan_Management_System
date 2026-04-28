package com.lms.backend.dto;

import com.lms.backend.entity.RepaymentSchedule.ScheduleStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RepaymentScheduleDto {
    private Long id;
    private Long loanId;
    private LocalDateTime dueDate;
    private BigDecimal amount;
    private ScheduleStatus status;

    // Constructors
    public RepaymentScheduleDto() {}

    public RepaymentScheduleDto(Long id, Long loanId, LocalDateTime dueDate, BigDecimal amount, ScheduleStatus status) {
        this.id = id;
        this.loanId = loanId;
        this.dueDate = dueDate;
        this.amount = amount;
        this.status = status;
    }

    // Builder Replacement
    public static RepaymentScheduleDtoBuilder builder() {
        return new RepaymentScheduleDtoBuilder();
    }

    public static class RepaymentScheduleDtoBuilder {
        private Long id;
        private Long loanId;
        private LocalDateTime dueDate;
        private BigDecimal amount;
        private ScheduleStatus status;

        public RepaymentScheduleDtoBuilder id(Long id) { this.id = id; return this; }
        public RepaymentScheduleDtoBuilder loanId(Long loanId) { this.loanId = loanId; return this; }
        public RepaymentScheduleDtoBuilder dueDate(LocalDateTime dueDate) { this.dueDate = dueDate; return this; }
        public RepaymentScheduleDtoBuilder amount(BigDecimal amount) { this.amount = amount; return this; }
        public RepaymentScheduleDtoBuilder status(ScheduleStatus status) { this.status = status; return this; }

        public RepaymentScheduleDto build() {
            return new RepaymentScheduleDto(id, loanId, dueDate, amount, status);
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public ScheduleStatus getStatus() { return status; }
    public void setStatus(ScheduleStatus status) { this.status = status; }
}
