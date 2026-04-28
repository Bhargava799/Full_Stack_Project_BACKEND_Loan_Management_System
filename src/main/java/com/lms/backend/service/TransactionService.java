package com.lms.backend.service;

import com.lms.backend.dto.TransactionDto;
import com.lms.backend.entity.Transaction;
import com.lms.backend.entity.Transaction.TransactionType;
import com.lms.backend.mapper.DtoMapper;
import com.lms.backend.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final DtoMapper dtoMapper;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository, DtoMapper dtoMapper) {
        this.transactionRepository = transactionRepository;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public void logTransaction(Long userId, TransactionType type, BigDecimal amount) {
        log.debug("Logging transaction for user_id: {}, type: {}, amount: {}", userId, type, amount);
        Transaction transaction = Transaction.builder()
                .userId(userId)
                .type(type)
                .amount(amount)
                .build();
        transactionRepository.save(transaction);
    }

    public Page<TransactionDto> getLogsByUserId(Long userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable)
                .map(dtoMapper::toTransactionDto);
    }

    public Page<TransactionDto> getAllLogs(Pageable pageable) {
        return transactionRepository.findAll(pageable)
                .map(dtoMapper::toTransactionDto);
    }
}
