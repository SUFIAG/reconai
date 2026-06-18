package com.reconiq.ports.input;

import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.ReconciliationJobId;

/**
 * Input port for reconciliation execution
 */
public interface RunReconciliationPort {
    void runReconciliation(ReconciliationJobId jobId);
    ReconciliationJob getJobStatus(ReconciliationJobId jobId);
}