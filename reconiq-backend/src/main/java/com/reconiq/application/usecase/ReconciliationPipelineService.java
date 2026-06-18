package com.reconiq.application.usecase;

import com.reconiq.domain.valueobject.ReconciliationJobId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Pipeline Orchestrator
 * Coordinates all reconciliation stages in sequence
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationPipelineService {

    private final ParseAndIngestTransactionsService parseAndIngestService;
    private final ReconciliationService reconciliationService;

    /**
     * Execute complete reconciliation pipeline
     * Stage 1: Upload (already done when this is called)
     * Stage 2: Parse and Ingest
     * Stage 3: Match Transactions
     * Stage 4: Detect Exceptions
     */
    public void executePipeline(ReconciliationJobId jobId) {
        log.info("=== Starting Reconciliation Pipeline for job: {} ===", jobId.getValue());

        try {
            // Stage 2: Parse CSV and ingest transactions
            log.info("Pipeline Stage 2/4: Parsing and ingesting transactions...");
            parseAndIngestService.parseAndIngestTransactions(jobId);

            // Stage 3 & 4: Run reconciliation (matching + exception detection)
            log.info("Pipeline Stage 3-4/4: Executing reconciliation...");
            reconciliationService.executeReconciliation(jobId);

            log.info("=== Pipeline completed successfully for job: {} ===", jobId.getValue());

        } catch (Exception e) {
            log.error("Pipeline failed for job: {}", jobId.getValue(), e);
            throw e;
        }
    }
}