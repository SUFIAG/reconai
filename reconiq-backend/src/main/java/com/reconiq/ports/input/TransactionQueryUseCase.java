package com.reconiq.ports.input;

import com.reconiq.application.dto.TransactionDTO;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.enums.TransactionSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/**
 * Input Port: Transaction Queries
 * Read-only operations with PAGINATION for API performance
 *
 * CQRS Pattern: Separate from command operations
 */
public interface TransactionQueryUseCase {

    /**
     * Get transaction by ID
     */
    TransactionDTO getTransactionById(String transactionId);

    /**
     * Find transactions with pagination and filtering
     */
    Page<TransactionDTO> findTransactions(TransactionFilter filter, Pageable pageable);

    /**
     * Export transactions (limited to prevent memory issues)
     * Returns max 10,000 rows
     */
    List<TransactionDTO> exportTransactions(TransactionFilter filter, int maxRows);

    /**
     * Get transaction statistics (for dashboard)
     */
    TransactionStatistics getStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * Enhanced filter with all query parameters
     */
    record TransactionFilter(
            TransactionStatus status,
            TransactionSource source,
            LocalDate dateFrom,
            LocalDate dateTo,
            String searchTerm,              // Searches description & reference
            java.math.BigDecimal minAmount,
            java.math.BigDecimal maxAmount,
            String currency
    ) {}

    record TransactionStatistics(
            long totalCount,
            long matchedCount,
            long unmatchedCount,
            long exceptionCount,
            java.math.BigDecimal totalAmount,
            java.math.BigDecimal matchedAmount,
            java.math.BigDecimal unmatchedAmount
    ) {}
}