package com.reconiq.domain.exception;

import com.reconiq.domain.valueobject.ReconciliationJobId;

public class ReconciliationJobNotFoundException extends DomainException {
    public ReconciliationJobNotFoundException(ReconciliationJobId id) {
        super("Reconciliation job not found: " + id.getValue());
    }
}