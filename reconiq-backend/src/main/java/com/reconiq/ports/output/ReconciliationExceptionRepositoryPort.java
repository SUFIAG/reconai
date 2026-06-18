package com.reconiq.ports.output;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.domain.valueobject.TransactionId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Output Port: Exception Persistence
 */
public interface ReconciliationExceptionRepositoryPort {

    ReconciliationException save(ReconciliationException exception);

    Optional<ReconciliationException> findById(ExceptionId id);

    Optional<ReconciliationException> findByTransactionId(TransactionId transactionId);

    List<ReconciliationException> findByStatus(ExceptionStatus status);

    List<ReconciliationException> findBySeverity(ExceptionSeverity severity);

    List<ReconciliationException> findByAssignedTo(String userId);

    List<ReconciliationException> findOpen();

    List<ReconciliationException> findCritical();

    long countByStatus(ExceptionStatus status);

    long countBySeverity(ExceptionSeverity severity);

    long countAll();
    BigDecimal calculateTotalFinancialImpact();
    List<ExceptionStatDTO> getTopExceptionsByType(int limit);

    // ExceptionStatDTO
    public record ExceptionStatDTO(
            String type,
            Long count,
            BigDecimal totalImpact,
            String maxSeverity
    ) {}
}