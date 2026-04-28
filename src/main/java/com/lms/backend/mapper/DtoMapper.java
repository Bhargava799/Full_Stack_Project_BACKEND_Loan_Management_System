package com.lms.backend.mapper;

import com.lms.backend.dto.*;
import com.lms.backend.entity.*;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    public LoanDto toLoanDto(Loan loan) {
        if (loan == null) return null;
        return LoanDto.builder()
                .id(loan.getId())
                .borrowerId(loan.getBorrower().getId())
                .borrowerName(loan.getBorrower().getName())
                .lenderId(loan.getLender() != null ? loan.getLender().getId() : null)
                .lenderName(loan.getLender() != null ? loan.getLender().getName() : null)
                .amount(loan.getAmount())
                .interestRate(loan.getInterestRate())
                .durationMonths(loan.getDurationMonths())
                .status(loan.getStatus())
                .createdAt(loan.getCreatedAt())
                .updatedAt(loan.getUpdatedAt())
                .build();
    }

    public PaymentDto toPaymentDto(Payment payment) {
        if (payment == null) return null;
        return PaymentDto.builder()
                .id(payment.getId())
                .loanId(payment.getLoan().getId())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .dueDate(payment.getDueDate())
                .status(payment.getStatus())
                .build();
    }

    public TransactionDto toTransactionDto(Transaction transaction) {
        if (transaction == null) return null;
        return TransactionDto.builder()
                .id(transaction.getId())
                .userId(transaction.getUserId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .timestamp(transaction.getTimestamp())
                .build();
    }

    public RepaymentScheduleDto toRepaymentScheduleDto(RepaymentSchedule schedule) {
        if (schedule == null) return null;
        return RepaymentScheduleDto.builder()
                .id(schedule.getId())
                .loanId(schedule.getLoan().getId())
                .dueDate(schedule.getDueDate())
                .amount(schedule.getAmount())
                .status(schedule.getStatus())
                .build();
    }
}
