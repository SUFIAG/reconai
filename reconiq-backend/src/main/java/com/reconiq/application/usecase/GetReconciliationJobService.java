package com.reconiq.application.usecase;

import com.reconiq.application.service.ReconciliationJobProcessor;
import com.reconiq.domain.exception.ReconciliationJobNotFoundException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.input.RunReconciliationPort;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case: Query reconciliation job status and run reconciliation
 * Delegates actual reconciliation to ReconciliationJobProcessor
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GetReconciliationJobService implements RunReconciliationPort {

    private final ReconciliationJobRepositoryPort jobRepositoryPort;
    private final ReconciliationJobProcessor jobProcessor;

    @Override
    @Transactional
    public void runReconciliation(ReconciliationJobId jobId) {
        log.info("Starting reconciliation for job: {}", jobId.getValue());

        ReconciliationJob job = getJobStatus(jobId);

        // Execute reconciliation asynchronously using the job processor
        jobProcessor.processJobAsync(job)
            .whenComplete((result, error) -> {
                if (error != null) {
                    log.error("Async reconciliation failed for job {}: {}", jobId.getValue(), error.getMessage());
                } else {
                    log.info("Async reconciliation completed for job: {}", jobId.getValue());
                }
            });

        log.info("Reconciliation started asynchronously for job: {}", jobId.getValue());
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationJob getJobStatus(ReconciliationJobId jobId) {
        log.debug("Fetching job status: {}", jobId.getValue());

        return jobRepositoryPort.findById(jobId)
                .orElseThrow(() -> new ReconciliationJobNotFoundException(jobId));
    }
}