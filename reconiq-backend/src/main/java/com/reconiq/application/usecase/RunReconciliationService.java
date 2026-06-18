package com.reconiq.application.usecase;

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
 * Use case: Run reconciliation pipeline
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RunReconciliationService implements RunReconciliationPort {

    private final ReconciliationJobRepositoryPort jobRepositoryPort;
    private final ReconciliationPipelineService pipelineService;

    @Override
    @Transactional
    public void runReconciliation(ReconciliationJobId jobId) {
        log.info("Triggering reconciliation pipeline for job: {}", jobId.getValue());

        // Verify job exists
        getJobStatus(jobId);

        // Execute complete pipeline (Stage 2-4)
        pipelineService.executePipeline(jobId);
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationJob getJobStatus(ReconciliationJobId jobId) {
        log.debug("Fetching job status: {}", jobId.getValue());

        return jobRepositoryPort.findById(jobId)
                .orElseThrow(() -> new ReconciliationJobNotFoundException(jobId));
    }
}