package com.lms.backend.controller;

import com.lms.backend.dto.PaymentDto;
import com.lms.backend.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/pay")
    @PreAuthorize("hasRole('BORROWER')")
    public ResponseEntity<PaymentDto> payInstallment(
            @RequestParam("loanId") Long loanId,
            @Valid @RequestBody PaymentDto paymentDto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(paymentService.processPayment(loanId, paymentDto, authentication.getName()));
    }

    @GetMapping("/loan/{loanId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<PaymentDto>> getPaymentsByLoan(
            @PathVariable Long loanId,
            Authentication authentication,
            Pageable pageable
    ) {
        return ResponseEntity.ok(paymentService.getPaymentsByLoan(loanId, authentication.getName(), pageable));
    }
}
