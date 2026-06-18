package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.ReconciliationJobEntity;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PHASE 5: JPA Reconciliation Job Repository
 * Enhanced with idempotency support
 */
@Repository
public interface JpaReconciliationJobRepository extends JpaRepository<ReconciliationJobEntity, String> {

    Optional<ReconciliationJobEntity> findByIdempotencyKey(String idempotencyKey);

    Page<ReconciliationJobEntity> findByStatus(ReconciliationJobStatus status, Pageable pageable);

    List<ReconciliationJobEntity> findByStatus(ReconciliationJobStatus status);

    List<ReconciliationJobEntity> findByUploadedBy(String uploadedBy);

    List<ReconciliationJobEntity> findByStartedAtBetween(LocalDateTime start, LocalDateTime end);

    long countByStatus(ReconciliationJobStatus status);

    List<ReconciliationJobEntity> findTopByOrderByStartedAtDesc(Pageable pageable);
}