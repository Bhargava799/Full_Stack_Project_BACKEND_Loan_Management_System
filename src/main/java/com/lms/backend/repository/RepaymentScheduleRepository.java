package com.lms.backend.repository;

import com.lms.backend.entity.RepaymentSchedule;
import com.lms.backend.entity.RepaymentSchedule.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RepaymentScheduleRepository extends JpaRepository<RepaymentSchedule, Long> {
    List<RepaymentSchedule> findByLoanId(Long loanId);
    
    Optional<RepaymentSchedule> findFirstByLoanIdAndStatusInOrderByDueDateAsc(
            Long loanId, List<ScheduleStatus> statuses);

    List<RepaymentSchedule> findAllByStatusAndDueDateBefore(
            ScheduleStatus status, LocalDateTime now);

    // Analytics: Count of unique loans that have at least one OVERDUE payment
    @Query("SELECT COUNT(DISTINCT s.loan.id) FROM RepaymentSchedule s WHERE s.status = 'OVERDUE'")
    Long countLoansWithOverduePayments();

    // Analytics: Calculate total interest revenue from PAID installments
    // Since EMI = (Principal + Interest) / Duration
    // Realized Interest per PAID installment = (Principal * InterestRate / 1200)
    @Query("SELECT COALESCE(SUM(s.loan.amount * s.loan.interestRate / 1200), 0) FROM RepaymentSchedule s WHERE s.status = 'PAID'")
    BigDecimal calculateTotalRealizedInterest();
}
