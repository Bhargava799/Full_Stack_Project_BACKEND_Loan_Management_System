package com.lms.backend.controller;

import com.lms.backend.dto.LoanDto;
import com.lms.backend.service.LoanService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private static final Logger log = LoggerFactory.getLogger(LoanController.class);
    private final LoanService loanService;

    @Autowired
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('BORROWER')")
    public ResponseEntity<LoanDto> applyForLoan(
            @Valid @RequestBody LoanDto loanDto,
            Authentication authentication
    ) {
        return new ResponseEntity<>(
                loanService.applyForLoan(loanDto, authentication.getName()),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('LENDER')")
    public ResponseEntity<LoanDto> approveLoan(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(loanService.approveLoan(id, authentication.getName()));
    }

    @PutMapping("/{id}/disburse")
    @PreAuthorize("hasRole('LENDER') or hasRole('ADMIN')")
    public ResponseEntity<LoanDto> disburseLoan(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(loanService.disburseLoan(id, authentication.getName()));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('LENDER')")
    public ResponseEntity<LoanDto> rejectLoan(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(loanService.rejectLoan(id, authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LoanDto> getLoanById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(loanService.getLoanById(id, authentication.getName()));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ADMIN') or isAuthenticated()")
    public ResponseEntity<Page<LoanDto>> getLoansByUserId(
            @PathVariable Long userId,
            Authentication authentication,
            Pageable pageable
    ) {
        return ResponseEntity.ok(loanService.getLoansByUserId(userId, authentication.getName(), pageable));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'LENDER', 'ANALYST')")
    public ResponseEntity<Page<LoanDto>> getAllLoans(Pageable pageable) {
        return ResponseEntity.ok(loanService.getAllLoans(pageable));
    }
}
