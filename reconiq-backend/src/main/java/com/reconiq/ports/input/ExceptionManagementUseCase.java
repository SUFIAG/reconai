package com.reconiq.ports.input;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.valueobject.ExceptionId;

import java.util.List;

/**
 * Input Port: Exception Management
 * Workflow for handling reconciliation exceptions
 */
public interface ExceptionManagementUseCase {

    ExceptionResult getException(ExceptionId id);

    List<ExceptionResult> getOpenExceptions();

    List<ExceptionResult> getExceptionsBySeverity(ExceptionSeverity severity);

    /**
     * Assign exception to user
     * Idempotent operation
     */
    void assignException(ExceptionId id, String userId);

    /**
     * Resolve exception with notes
     * Immutable audit trail
     */
    void resolveException(ExceptionId id, String resolutionNotes, String resolvedBy);

    /**
     * Dismiss exception (false positive)
     */
    void dismissException(ExceptionId id, String reason, String dismissedBy);

    /**
     * Escalate exception to higher severity
     */
    void escalateException(ExceptionId id, String escalatedBy);

    /**
     * Request AI explanation for exception
     * Async operation - returns immediately
     */
    void requestAIExplanation(ExceptionId id);

    record ExceptionResult(
            String id,
            String transactionId,
            String type,
            String severity,
            String description,
            String financialImpact,
            String currency,
            String status,
            String assignedTo,
            String resolutionNotes,
            AIExplanationResult aiExplanation,
            String detectedAt,
            String resolvedAt
    ) {}

    record AIExplanationResult(
            String cause,
            String explanation,
            String suggestedAction,
            double confidence,
            String generatedAt
    ) {}
}