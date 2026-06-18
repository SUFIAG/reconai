package com.reconiq.domain.repository;

import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;

import java.util.List;
import java.util.Optional;

public interface ReconciliationExceptionRepository {
    ReconciliationException save(ReconciliationException exception);
    Optional<ReconciliationException> findById(ExceptionId id);
    List<ReconciliationException> findByStatus(ExceptionStatus status);
    List<ReconciliationException> findBySeverity(ExceptionSeverity severity);
    List<ReconciliationException> findByAssignedTo(String userId);
    List<ReconciliationException> findOpenExceptions();
    long countByStatus(ExceptionStatus status);
}