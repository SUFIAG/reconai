package com.reconiq.domain.repository;

import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.valueobject.ReconciliationJobId;

import java.util.List;
import java.util.Optional;

public interface ReconciliationJobRepository {
    ReconciliationJob save(ReconciliationJob job);
    Optional<ReconciliationJob> findById(ReconciliationJobId id);
    List<ReconciliationJob> findByStatus(ReconciliationJobStatus status);
    List<ReconciliationJob> findByUploadedBy(String userId);
    List<ReconciliationJob> findRecentJobs(int limit);
}