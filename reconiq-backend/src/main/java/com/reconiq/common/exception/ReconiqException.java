package com.reconiq.common.exception;

/**
 * Base exception for all ReconIQ exceptions
 * Serves as the root of the exception hierarchy
 */
public abstract class ReconiqException extends RuntimeException {

    private final String errorCode;

    protected ReconiqException(String message) {
        super(message);
        this.errorCode = null;
    }

    protected ReconiqException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    protected ReconiqException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
    }

    protected ReconiqException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
