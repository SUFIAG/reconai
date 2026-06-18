package com.reconiq.domain.exception;

import com.reconiq.domain.valueobject.TransactionId;

public class TransactionNotFoundException extends DomainException {

    public TransactionNotFoundException(TransactionId id) {
        super("Transaction not found with ID: " + id.getValue());
    }

    public TransactionNotFoundException(String externalId) {
        super("Transaction not found with external ID: " + externalId);
    }
}
