package com.reconiq.ports.input;

import com.reconiq.domain.valueobject.ReconciliationJobId;

/**
 * Input Port: Reconciliation Execution
 * Stage 3 of Reconciliation Pipeline
 */
public interface ReconciliationUseCase {

    /**
     * Execute reconciliation matching
     * Uses 4 strategies with priority-based execution
     */
    ReconciliationResult executeReconciliation(ReconciliationJobId jobId);

    /**
     * Get reconciliation job status and results
     */
    ReconciliationJobResult getJobStatus(ReconciliationJobId jobId);

    record ReconciliationResult(
            String jobId,
            int totalTransactions,
            int matchedCount,
            int unmatchedCount,
            double matchRate,
            long durationMs,
            MatchingBreakdown breakdown
    ) {}

    record MatchingBreakdown(
            int exactMatches,
            int feeMatches,
            int dateToleranceMatches,
            int fuzzyMatches
    ) {}

    record ReconciliationJobResult(
            String jobId,
            String status,
            String fileName,
            String uploadedBy,
            Integer totalRecords,
            Integer matchedRecords,
            Integer unmatchedRecords,
            Integer exceptionsCount,
            Double matchRate,
            Double exceptionRate,
            Double progressPercentage,
            String startedAt,
            String completedAt,
            String errorMessage
    ) {}
}