package com.reconiq.domain.repository;

import com.reconiq.domain.enums.TransactionSource;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.TransactionId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository {
    TransactionRecord save(TransactionRecord transaction);

    Optional<TransactionRecord> findById(TransactionId id);

    Optional<TransactionRecord> findByExternalId(String externalId);

    List<TransactionRecord> findByStatus(TransactionStatus status);

    List<TransactionRecord> findByDateRange(LocalDate startDate, LocalDate endDate);

    List<TransactionRecord> findUnmatchedTransactions();
    
    /**
     * Find unmatched transactions by source system
     */
    default List<TransactionRecord> findUnmatchedBySource(TransactionSource source) {
        return findUnmatchedTransactions().stream()
            .filter(t -> t.getSource() == source)
            .toList();
    }

    void saveAll(List<TransactionRecord> transactions);

    long countByStatus(TransactionStatus status);
}
