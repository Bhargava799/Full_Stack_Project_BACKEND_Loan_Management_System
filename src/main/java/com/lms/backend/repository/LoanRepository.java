package com.lms.backend.repository;

import com.lms.backend.entity.Loan;
import com.lms.backend.entity.Loan.LoanStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    
    @EntityGraph(attributePaths = {"borrower", "lender"})
    Page<Loan> findByBorrowerId(Long borrowerId, Pageable pageable);
    
    Long countByStatus(LoanStatus status);
    
    Long countByStatusIn(List<LoanStatus> statuses);

    @EntityGraph(attributePaths = {"borrower", "lender"})
    Page<Loan> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"borrower", "lender"})
    Page<Loan> findByStatusIn(List<LoanStatus> statuses, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM Loan l WHERE l.id = :id")
    Optional<Loan> findByIdWithLock(Long id);
}
