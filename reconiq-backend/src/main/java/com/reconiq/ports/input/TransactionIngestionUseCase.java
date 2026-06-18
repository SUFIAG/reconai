package com.reconiq.ports.input;

import com.reconiq.domain.valueobject.ReconciliationJobId;

import java.util.List;

/**
 * Input Port: Transaction Ingestion
 * Stage 2 of Reconciliation Pipeline
 */
public interface TransactionIngestionUseCase {

    /**
     * Ingest transactions from uploaded CSV file
     * Uses batch processing for memory efficiency
     */
    IngestionResult ingestTransactions(ReconciliationJobId jobId);

    record IngestionResult(
            String jobId,
            int totalProcessed,
            int totalSkipped,
            List<String> errors
    ) {}
}