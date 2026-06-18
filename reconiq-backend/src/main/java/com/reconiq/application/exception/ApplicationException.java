package com.reconiq.application.exception;

import com.reconiq.common.exception.ReconiqException;

/**
 * Base exception for application layer (use case) failures
 */
public abstract class ApplicationException extends ReconiqException {

    protected ApplicationException(String message) {
        super(message);
    }

    protected ApplicationException(String message, String errorCode) {
        super(message, errorCode);
    }

    protected ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }

    protected ApplicationException(String message, String errorCode, Throwable cause) {
        super(message, errorCode, cause);
    }
}