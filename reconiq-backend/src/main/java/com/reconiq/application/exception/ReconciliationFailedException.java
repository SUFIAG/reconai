package com.reconiq.application.exception;

public class ReconciliationFailedException extends ApplicationException {

    public ReconciliationFailedException(String message) {
        super(message);
    }

    public ReconciliationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}