package com.reconiq.ports.output;

import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Output Port: Reconciliation Job Repository
 * ENHANCED with idempotency support
 */
public interface ReconciliationJobRepositoryPort {

    ReconciliationJob save(ReconciliationJob job);

    Optional<ReconciliationJob> findById(ReconciliationJobId id);

    /**
     * IDEMPOTENCY: Find by idempotency key
     */
    Optional<ReconciliationJob> findByIdempotencyKey(IdempotencyKey key);

    Page<ReconciliationJob> findAll(Pageable pageable);

    List<ReconciliationJob> findByStatus(ReconciliationJobStatus status);

    Page<ReconciliationJob> findByStatus(ReconciliationJobStatus status, Pageable pageable);

    List<ReconciliationJob> findByUploadedBy(String uploadedBy);

    List<ReconciliationJob> findByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    long countByStatus(ReconciliationJobStatus status);

    long countAll();

    void deleteById(ReconciliationJobId id);

    List<ReconciliationJob> findRecent(int limit);
}