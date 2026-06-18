package com.reconiq.domain.exception;

import com.reconiq.domain.valueobject.ExceptionId;

public class ExceptionNotFoundException extends DomainException {
    public ExceptionNotFoundException(ExceptionId id) {
        super("Exception not found: " + id.getValue());
    }
}