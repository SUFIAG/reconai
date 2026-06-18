package com.reconiq.application.exception;

/**
 * Bad Request Exception
 * Thrown when request validation fails
 */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}

