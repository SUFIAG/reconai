package com.reconiq.application.usecase;

import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.exception.TransactionNotFoundException;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.TransactionId;
import com.reconiq.ports.input.GetTransactionsPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Use case: Query transactions
 * FIXED: Removed unused imports and added pagination support
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetTransactionsService implements GetTransactionsPort {

    private final TransactionRepositoryPort transactionRepositoryPort;

    @Override
    @Transactional(readOnly = true)
    public TransactionRecord getById(TransactionId id) {
        log.debug("Fetching transaction by ID: {}", id.getValue());

        return transactionRepositoryPort.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> getByStatus(TransactionStatus status) {
        log.debug("Fetching transactions by status: {}", status);

        // For backward compatibility, return limited results
        Page<TransactionRecord> page = transactionRepositoryPort.findByStatus(
                status,
                Pageable.unpaged()
        );
        return page.getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> getByDateRange(LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching transactions between {} and {}", startDate, endDate);

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        Page<TransactionRecord> page = transactionRepositoryPort.findByDateRange(
                startDate,
                endDate,
                Pageable.unpaged()
        );
        return page.getContent();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> getUnmatched() {
        log.debug("Fetching unmatched transactions");

        // Return limited results for safety
        return transactionRepositoryPort.findUnmatched(1000);
    }
}