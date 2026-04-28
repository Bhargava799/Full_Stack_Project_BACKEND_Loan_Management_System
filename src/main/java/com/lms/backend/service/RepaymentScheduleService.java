package com.lms.backend.service;

import com.lms.backend.dto.RepaymentScheduleDto;
import com.lms.backend.entity.Loan;
import com.lms.backend.entity.RepaymentSchedule;
import com.lms.backend.entity.RepaymentSchedule.ScheduleStatus;
import com.lms.backend.mapper.DtoMapper;
import com.lms.backend.repository.RepaymentScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class RepaymentScheduleService {

    private static final Logger log = LoggerFactory.getLogger(RepaymentScheduleService.class);
    private final RepaymentScheduleRepository scheduleRepository;
    private final DtoMapper dtoMapper;

    @Autowired
    public RepaymentScheduleService(RepaymentScheduleRepository scheduleRepository, DtoMapper dtoMapper) {
        this.scheduleRepository = scheduleRepository;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public void generateSchedule(Loan loan) {
        log.info("Generating repayment schedule for Loan ID: {}", loan.getId());
        
        BigDecimal totalInterest = loan.getAmount()
                .multiply(loan.getInterestRate())
                .multiply(new BigDecimal(loan.getDurationMonths()))
                .divide(new BigDecimal("1200"), 2, RoundingMode.HALF_UP);

        BigDecimal totalRepayable = loan.getAmount().add(totalInterest);
        BigDecimal emi = totalRepayable.divide(new BigDecimal(loan.getDurationMonths()), 2, RoundingMode.HALF_UP);

        LocalDateTime firstDueDate = LocalDateTime.now().plusMonths(1);

        for (int i = 0; i < loan.getDurationMonths(); i++) {
            RepaymentSchedule schedule = RepaymentSchedule.builder()
                    .loan(loan)
                    .amount(emi)
                    .dueDate(firstDueDate.plusMonths(i))
                    .status(ScheduleStatus.PENDING)
                    .build();
            scheduleRepository.save(schedule);
        }
        log.info("Generated {} installments for Loan ID: {}", loan.getDurationMonths(), loan.getId());
    }

    @Transactional
    public void updateScheduleOnPayment(Long loanId) {
        log.debug("Updating schedule for Loan ID: {} after payment.", loanId);
        Optional<RepaymentSchedule> nextSchedule = scheduleRepository
                .findFirstByLoanIdAndStatusInOrderByDueDateAsc(
                        loanId, Arrays.asList(ScheduleStatus.PENDING, ScheduleStatus.OVERDUE));

        nextSchedule.ifPresent(schedule -> {
            schedule.setStatus(ScheduleStatus.PAID);
            scheduleRepository.save(schedule);
            log.debug("Installment ID: {} marked as PAID.", schedule.getId());
        });
    }

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void updateOverdueSchedules() {
        log.info("Running daily overdue schedule update task.");
        List<RepaymentSchedule> overdueCandidates = scheduleRepository.findAllByStatusAndDueDateBefore(
                ScheduleStatus.PENDING, LocalDateTime.now()
        );

        overdueCandidates.forEach(schedule -> {
            schedule.setStatus(ScheduleStatus.OVERDUE);
            scheduleRepository.save(schedule);
            log.warn("Installment ID: {} for Loan ID: {} marked as OVERDUE.", schedule.getId(), schedule.getLoan().getId());
        });
    }

    public List<RepaymentScheduleDto> getScheduleByLoan(Long loanId) {
        return scheduleRepository.findByLoanId(loanId)
                .stream()
                .map(dtoMapper::toRepaymentScheduleDto)
                .collect(Collectors.toList());
    }
}
