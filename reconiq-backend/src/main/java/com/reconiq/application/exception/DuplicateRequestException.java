package com.reconiq.application.exception;

/**
 * Thrown when duplicate request detected via idempotency key
 */
public class DuplicateRequestException extends ApplicationException {
    public DuplicateRequestException(String message) {
        super(message);
    }

    public DuplicateRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}