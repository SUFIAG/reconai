package com.reconiq.adapters.input.rest.controller;

import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.input.ReconciliationUseCase;
import com.reconiq.ports.input.TransactionIngestionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * PHASE 7: Reconciliation REST Controller
 * Handles reconciliation pipeline operations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/reconciliation")
@RequiredArgsConstructor
@Tag(name = "Reconciliation", description = "Reconciliation pipeline operations")
public class ReconciliationController {

    private final TransactionIngestionUseCase transactionIngestionUseCase;
    private final ReconciliationUseCase reconciliationUseCase;

    @PostMapping("/jobs/{jobId}/ingest")
    @Operation(summary = "Ingest transactions", description = "Parse CSV and ingest transactions for a job")
    public ResponseEntity<TransactionIngestionUseCase.IngestionResult> ingestTransactions(
            @PathVariable @NotBlank String jobId
    ) {
        log.info("Transaction ingestion request for job: {}", jobId);

        TransactionIngestionUseCase.IngestionResult result = transactionIngestionUseCase.ingestTransactions(
                ReconciliationJobId.of(jobId)
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/jobs/{jobId}/execute")
    @Operation(summary = "Execute reconciliation", description = "Execute matching and exception detection")
    public ResponseEntity<ReconciliationUseCase.ReconciliationResult> executeReconciliation(
            @PathVariable @NotBlank String jobId
    ) {
        log.info("Reconciliation execution request for job: {}", jobId);

        ReconciliationUseCase.ReconciliationResult result = reconciliationUseCase.executeReconciliation(
                ReconciliationJobId.of(jobId)
        );

        return ResponseEntity.ok(result);
    }

    @GetMapping("/jobs/{jobId}/status")
    @Operation(summary = "Get job status", description = "Get reconciliation job status and results")
    public ResponseEntity<ReconciliationUseCase.ReconciliationJobResult> getJobStatus(
            @PathVariable @NotBlank String jobId
    ) {
        log.info("Job status request for: {}", jobId);

        ReconciliationUseCase.ReconciliationJobResult result = reconciliationUseCase.getJobStatus(
                ReconciliationJobId.of(jobId)
        );

        return ResponseEntity.ok(result);
    }

    @PostMapping("/jobs/{jobId}/process-all")
    @Operation(summary = "Process complete pipeline", description = "Execute ingestion + reconciliation in one call")
    public ResponseEntity<ProcessAllResult> processAll(
            @PathVariable @NotBlank String jobId
    ) {
        log.info("Complete pipeline processing request for job: {}", jobId);

        // Step 1: Ingest transactions
        TransactionIngestionUseCase.IngestionResult ingestionResult =
                transactionIngestionUseCase.ingestTransactions(ReconciliationJobId.of(jobId));

        // Step 2: Execute reconciliation
        ReconciliationUseCase.ReconciliationResult reconciliationResult =
                reconciliationUseCase.executeReconciliation(ReconciliationJobId.of(jobId));

        ProcessAllResult result = new ProcessAllResult(
                ingestionResult,
                reconciliationResult
        );

        return ResponseEntity.ok(result);
    }

    public record ProcessAllResult(
            TransactionIngestionUseCase.IngestionResult ingestion,
            ReconciliationUseCase.ReconciliationResult reconciliation
    ) {}
}