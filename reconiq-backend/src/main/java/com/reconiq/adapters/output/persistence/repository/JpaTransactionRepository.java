package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.TransactionEntity;
import com.reconiq.domain.enums.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.QueryHint;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * PHASE 5: JPA Transaction Repository
 * Enhanced with streaming, pagination, and batch operations
 */
@Repository
public interface JpaTransactionRepository extends JpaRepository<TransactionEntity, String> {

    // ============================================
    // IDEMPOTENCY & DUPLICATE DETECTION
    // ============================================

    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    Optional<TransactionEntity> findByExternalId(String externalId);

    boolean existsByExternalId(String externalId);

    @Query("SELECT t.externalId as externalId, " +
            "CASE WHEN COUNT(t) > 0 THEN true ELSE false END as exists " +
            "FROM TransactionEntity t WHERE t.externalId IN :externalIds " +
            "GROUP BY t.externalId")
    List<ExternalIdExistsProjection> existsByExternalIds(@Param("externalIds") List<String> externalIds);

    interface ExternalIdExistsProjection {
        String getExternalId();
        Boolean getExists();
    }

    // ============================================
    // STREAMING FOR BATCH PROCESSING
    // ============================================

    @QueryHints(value = @QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "100"))
    @Query("SELECT t FROM TransactionEntity t")
    Stream<TransactionEntity> streamAll();

    @QueryHints(value = @QueryHint(name = org.hibernate.jpa.HibernateHints.HINT_FETCH_SIZE, value = "100"))
    @Query("SELECT t FROM TransactionEntity t WHERE t.status = :status")
    Stream<TransactionEntity> streamByStatus(@Param("status") TransactionStatus status);

    // ============================================
    // PAGINATION QUERIES
    // ============================================

    Page<TransactionEntity> findByStatus(TransactionStatus status, Pageable pageable);

    @Query("SELECT t FROM TransactionEntity t WHERE t.transactionDate BETWEEN :startDate AND :endDate")
    Page<TransactionEntity> findByDateRange(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    // ============================================
    // MATCHING QUERIES
    // ============================================

    @Query("SELECT t FROM TransactionEntity t WHERE t.status IN ('PENDING', 'UNMATCHED') ORDER BY t.transactionDate DESC")
    List<TransactionEntity> findUnmatched(Pageable pageable);

    @Query("SELECT t FROM TransactionEntity t WHERE t.status IN ('PENDING', 'UNMATCHED')")
    List<TransactionEntity> findAllUnmatched();

    @Query("SELECT t FROM TransactionEntity t WHERE t.status IN ('PENDING', 'UNMATCHED') " +
           "AND t.source = :source ORDER BY t.transactionDate DESC")
    List<TransactionEntity> findUnmatchedBySource(@Param("source") String source);

    @Query("SELECT t FROM TransactionEntity t WHERE t.status IN ('PENDING', 'UNMATCHED') " +
           "AND t.source = :targetSource " +
           "AND t.transactionDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.transactionDate DESC")
    List<TransactionEntity> findCandidatesForMatching(
            @Param("targetSource") String targetSource,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    Page<TransactionEntity> findByStatusIn(List<TransactionStatus> statuses, Pageable pageable);

    // ============================================
    // METRICS & COUNTS
    // ============================================

    long countByStatus(TransactionStatus status);

    @Query("SELECT COUNT(t) FROM TransactionEntity t WHERE t.status IN ('PENDING', 'UNMATCHED')")
    long countUnmatched();
}