package com.lms.backend.controller;

import com.lms.backend.dto.AnalyticsRiskDto;
import com.lms.backend.dto.AnalyticsSummaryDto;
import com.lms.backend.service.AnalyticsService;
import com.lms.backend.service.DataIntegrityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final DataIntegrityService dataIntegrityService;

    @Autowired
    public AnalyticsController(AnalyticsService analyticsService, DataIntegrityService dataIntegrityService) {
        this.analyticsService = analyticsService;
        this.dataIntegrityService = dataIntegrityService;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ANALYST') or hasRole('ADMIN')")
    public ResponseEntity<AnalyticsSummaryDto> getSummary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/risk")
    @PreAuthorize("hasRole('ANALYST') or hasRole('ADMIN')")
    public ResponseEntity<AnalyticsRiskDto> getRisk() {
        return ResponseEntity.ok(analyticsService.getRiskMetrics());
    }

    @GetMapping("/audit/{loanId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> verifyLoanIntegrity(@PathVariable Long loanId) {
        dataIntegrityService.verifyLoanIntegrity(loanId);
        return ResponseEntity.ok("Ledger consistent for Loan ID: " + loanId);
    }
}
