package com.reconiq.application.exception;

/**
 * CSV parsing exception with optional row tracking
 */
public class CsvParseException extends ApplicationException {

    private final Integer rowNumber;

    // Constructor with row number
    public CsvParseException(String message, int rowNumber) {
        super(message);
        this.rowNumber = rowNumber;
    }

    public CsvParseException(String message, int rowNumber, Throwable cause) {
        super(message, cause);
        this.rowNumber = rowNumber;
    }

    // Constructor without row number (for file-level errors)
    public CsvParseException(String message) {
        super(message);
        this.rowNumber = null;
    }

    public CsvParseException(String message, Throwable cause) {
        super(message, cause);
        this.rowNumber = null;
    }

    public Integer getRowNumber() {
        return rowNumber;
    }

    public boolean hasRowNumber() {
        return rowNumber != null;
    }
}