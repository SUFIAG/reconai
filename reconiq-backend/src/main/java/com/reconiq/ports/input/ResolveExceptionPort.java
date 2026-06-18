package com.reconiq.ports.input;

import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;

import java.util.List;

/**
 * Input port for exception management
 */
public interface ResolveExceptionPort {
    ReconciliationException getException(ExceptionId id);
    List<ReconciliationException> getOpenExceptions();
    void assignException(ExceptionId id, String userId);
    void resolveException(ExceptionId id, String resolutionNotes);
    void dismissException(ExceptionId id, String reason);
    void escalateException(ExceptionId id);
}