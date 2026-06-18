package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.ReconciliationExceptionEntity;
import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for Reconciliation Exceptions
 * FIXED: Added missing methods
 */
@Repository
public interface JpaReconciliationExceptionRepository extends JpaRepository<ReconciliationExceptionEntity, String> {

    Optional<ReconciliationExceptionEntity> findByTransactionId(String transactionId);

    List<ReconciliationExceptionEntity> findByStatus(ExceptionStatus status);

    List<ReconciliationExceptionEntity> findBySeverity(ExceptionSeverity severity);

    List<ReconciliationExceptionEntity> findByAssignedTo(String userId);

    @Query("SELECT e FROM ReconciliationExceptionEntity e WHERE e.status = 'OPEN' ORDER BY e.severity DESC, e.detectedAt ASC")
    List<ReconciliationExceptionEntity> findOpen();

    long countByStatus(ExceptionStatus status);

    long countBySeverity(ExceptionSeverity severity);

    @Query("SELECT COALESCE(SUM(e.financialImpact), 0) FROM ReconciliationExceptionEntity e")
    BigDecimal calculateTotalFinancialImpact();

    @Query("""
            SELECT new com.reconiq.ports.output.ReconciliationExceptionRepositoryPort$ExceptionStatDTO(
                CAST(e.type AS string),
                COUNT(e),
                COALESCE(SUM(e.financialImpact), 0),
                MAX(CAST(e.severity AS string))
            )
            FROM ReconciliationExceptionEntity e
            GROUP BY e.type
            ORDER BY COUNT(e) DESC
            LIMIT :limit
            """)
    List<ReconciliationExceptionRepositoryPort.ExceptionStatDTO> getTopExceptionsByType(@Param("limit") int limit);
}