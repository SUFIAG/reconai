package com.reconiq.ports.output;

import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.TransactionId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Output Port: Transaction Persistence
 * Repository pattern with idempotency support
 *
 * ENHANCEMENTS:
 * - Pagination for API performance
 * - Streaming for batch processing (memory-efficient)
 * - Indexed queries for fast lookups
 */
public interface TransactionRepositoryPort {

    /**
     * Save transaction with idempotency check
     * If idempotency key exists, return existing transaction
     */
    TransactionRecord save(TransactionRecord transaction);

    /**
     * Bulk save with transaction boundary
     * Uses JDBC batch inserts for performance
     */
    void saveAll(List<TransactionRecord> transactions);

    /**
     * BATCH PROCESSING: Stream transactions to avoid loading all in memory
     * Use try-with-resources to ensure stream is closed
     *
     * Example:
     * try (Stream<TransactionRecord> stream = repository.streamAll()) {
     *     stream.forEach(transaction -> processTransaction(transaction));
     * }
     */
    Stream<TransactionRecord> streamAll();

    /**
     * Stream by status for batch reconciliation
     */
    Stream<TransactionRecord> streamByStatus(TransactionStatus status);

    /**
     * Find by ID
     */
    Optional<TransactionRecord> findById(TransactionId id);

    /**
     * Find all transactions with PAGINATION
     * Returns all transactions regardless of status
     */
    Page<TransactionRecord> findAll(Pageable pageable);

    /**
     * Find by idempotency key (for retry detection)
     * CRITICAL: Indexed for fast lookups
     */
    Optional<TransactionRecord> findByIdempotencyKey(IdempotencyKey key);

    /**
     * Find by external ID (from source system)
     * CRITICAL: Indexed for duplicate detection
     */
    Optional<TransactionRecord> findByExternalId(String externalId);

    /**
     * Query by status with PAGINATION
     * Prevents memory issues with large datasets
     */
    Page<TransactionRecord> findByStatus(TransactionStatus status, Pageable pageable);

    /**
     * Query by date range with PAGINATION
     */
    Page<TransactionRecord> findByDateRange(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    /**
     * Find unmatched transactions for reconciliation
     * Returns limited result set to prevent memory issues
     */
    List<TransactionRecord> findUnmatched(int limit);

    /**
     * Find ALL unmatched transactions (for batch matching)
     * WARNING: Can return large result sets
     */
    List<TransactionRecord> findAllUnmatched();

    /**
     * Find unmatched transactions from specific source system
     * Used for cross-system matching
     */
    List<TransactionRecord> findUnmatchedBySource(String source);

    /**
     * Find candidate transactions for matching
     * Filters by target source and date range for efficient matching
     */
    List<TransactionRecord> findCandidatesForMatching(
            String targetSource,
            LocalDate startDate,
            LocalDate endDate
    );

    /**
     * Find unmatched with PAGINATION (for UI)
     */
    Page<TransactionRecord> findUnmatched(Pageable pageable);

    /**
     * Count by status (for metrics)
     * Uses COUNT query - no entity loading
     */
    long countByStatus(TransactionStatus status);

    /**
     * Check if transaction exists (for duplicate detection)
     * Uses EXISTS query - fastest check
     */
    boolean existsByExternalId(String externalId);

    /**
     * Batch exists check for bulk imports
     * Returns map of externalId -> exists
     */
    java.util.Map<String, Boolean> existsByExternalIds(List<String> externalIds);
}