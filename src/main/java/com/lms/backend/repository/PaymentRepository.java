package com.lms.backend.repository;

import com.lms.backend.entity.Payment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    @EntityGraph(attributePaths = "loan")
    Page<Payment> findByLoanId(Long loanId, Pageable pageable);
}
