package com.reconiq.application.service;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.ports.input.ExceptionManagementUseCase;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exception Management Service
 * Implements business logic for managing reconciliation exceptions
 * Following Hexagonal Architecture: Use Case Implementation
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ExceptionManagementService implements ExceptionManagementUseCase {

    private final ReconciliationExceptionRepositoryPort exceptionRepository;

    @Override
    @Transactional(readOnly = true)
    public ExceptionResult getException(ExceptionId id) {
        log.debug("Getting exception: {}", id.getValue());
        ReconciliationException exception = exceptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + id.getValue()));
        return mapToResult(exception);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExceptionResult> getOpenExceptions() {
        log.debug("Getting all open exceptions");
        return exceptionRepository.findOpen().stream()
                .map(this::mapToResult)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExceptionResult> getExceptionsBySeverity(ExceptionSeverity severity) {
        log.debug("Getting exceptions by severity: {}", severity);
        return exceptionRepository.findBySeverity(severity).stream()
                .map(this::mapToResult)
                .toList();
    }

    @Override
    public void assignException(ExceptionId id, String userId) {
        log.info("Assigning exception {} to user {}", id.getValue(), userId);
        ReconciliationException exception = exceptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + id.getValue()));

        exception.assignTo(userId);
        exceptionRepository.save(exception);

        log.info("Exception {} assigned successfully", id.getValue());
    }

    @Override
    public void resolveException(ExceptionId id, String resolutionNotes, String resolvedBy) {
        log.info("Resolving exception {} by user {}", id.getValue(), resolvedBy);

        ReconciliationException exception = exceptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + id.getValue()));

        // Use domain method to resolve
        exception.resolve(resolutionNotes != null ? resolutionNotes : "Resolved by " + resolvedBy);

        exceptionRepository.save(exception);

        log.info("Exception {} resolved successfully", id.getValue());
    }

    @Override
    public void dismissException(ExceptionId id, String reason, String dismissedBy) {
        log.info("Dismissing exception {} by user {}", id.getValue(), dismissedBy);

        ReconciliationException exception = exceptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + id.getValue()));

        // Use domain method to dismiss
        String notes = reason != null ? reason : "Dismissed by " + dismissedBy;
        exception.dismiss(notes);

        exceptionRepository.save(exception);

        log.info("Exception {} dismissed successfully", id.getValue());
    }

    @Override
    public void escalateException(ExceptionId id, String escalatedBy) {
        log.info("Escalating exception {} by user {}", id.getValue(), escalatedBy);

        ReconciliationException exception = exceptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + id.getValue()));

        // Use domain method to escalate
        exception.escalate();

        exceptionRepository.save(exception);

        log.info("Exception {} escalated successfully to severity {}", id.getValue(), exception.getSeverity());
    }

    @Override
    public void requestAIExplanation(ExceptionId id) {
        log.info("Requesting AI explanation for exception {}", id.getValue());
        // TODO: Implement AI explanation request - async operation
        throw new UnsupportedOperationException("AI explanation not yet implemented");
    }

    /**
     * Additional method: Add comment to exception
     */
    public void addComment(ExceptionId id, String comment, String commentedBy) {
        log.info("Adding comment to exception {} by user {}", id.getValue(), commentedBy);

        ReconciliationException exception = exceptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exception not found: " + id.getValue()));

        // Append comment with timestamp
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String formattedComment = String.format("[%s] %s: %s", timestamp, commentedBy, comment);

        // Use domain method to add comment
        exception.addComment(formattedComment);

        exceptionRepository.save(exception);

        log.info("Comment added to exception {} successfully", id.getValue());
    }

    /**
     * Additional method: Bulk resolve exceptions
     */
    public BulkOperationResult bulkResolve(List<String> exceptionIds, String notes, String resolvedBy) {
        log.info("Bulk resolving {} exceptions by user {}", exceptionIds.size(), resolvedBy);

        int successCount = 0;
        int failedCount = 0;

        for (String idStr : exceptionIds) {
            try {
                ExceptionId id = ExceptionId.of(idStr);
                resolveException(id, notes, resolvedBy);
                successCount++;
            } catch (Exception e) {
                log.error("Failed to resolve exception {}: {}", idStr, e.getMessage());
                failedCount++;
            }
        }

        log.info("Bulk resolve completed: {} succeeded, {} failed", successCount, failedCount);
        return new BulkOperationResult(successCount, failedCount);
    }

    private ExceptionResult mapToResult(ReconciliationException exception) {
        AIExplanationResult aiResult = null;
        if (exception.getAiExplanation() != null) {
            var ai = exception.getAiExplanation();
            aiResult = new AIExplanationResult(
                    ai.getCause(),
                    ai.getExplanation(),
                    ai.getSuggestedAction(),
                    ai.getConfidence(),
                    ai.getGeneratedAt().toString()
            );
        }

        return new ExceptionResult(
                exception.getId().getValue(),
                exception.getTransactionId() != null ? exception.getTransactionId().getValue() : null,
                exception.getType().name(),
                exception.getSeverity().name(),
                exception.getDescription(),
                exception.getFinancialImpact() != null ? exception.getFinancialImpact().getAmount().toString() : null,
                exception.getFinancialImpact() != null ? exception.getFinancialImpact().getCurrencyCode() : null,
                exception.getStatus().name(),
                exception.getAssignedTo(),
                exception.getResolutionNotes(),
                aiResult,
                exception.getDetectedAt().toString(),
                exception.getResolvedAt() != null ? exception.getResolvedAt().toString() : null
        );
    }

    // Inner class for bulk operation result
    public record BulkOperationResult(int successCount, int failedCount) {}
}

