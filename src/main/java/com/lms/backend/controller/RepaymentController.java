package com.lms.backend.controller;

import com.lms.backend.dto.RepaymentScheduleDto;
import com.lms.backend.service.RepaymentScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repayments")
public class RepaymentController {

    private final RepaymentScheduleService repaymentScheduleService;

    @Autowired
    public RepaymentController(RepaymentScheduleService repaymentScheduleService) {
        this.repaymentScheduleService = repaymentScheduleService;
    }

    @GetMapping("/loan/{loanId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<RepaymentScheduleDto>> getScheduleByLoan(
            @PathVariable Long loanId
    ) {
        return ResponseEntity.ok(repaymentScheduleService.getScheduleByLoan(loanId));
    }
}
