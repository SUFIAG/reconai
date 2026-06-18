package com.reconiq.ports.input;

import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.valueobject.TransactionId;

import java.time.LocalDate;
import java.util.List;

/**
 * Input port for transaction queries
 */
public interface GetTransactionsPort {
    TransactionRecord getById(TransactionId id);
    List<TransactionRecord> getByStatus(TransactionStatus status);
    List<TransactionRecord> getByDateRange(LocalDate startDate, LocalDate endDate);
    List<TransactionRecord> getUnmatched();
}