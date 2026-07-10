package com.reconiq.domain.enums;

public enum ExceptionType {
    MISSING_SETTLEMENT,
    AMOUNT_MISMATCH,
    DUPLICATE_TRANSACTION,
    DUPLICATE,  // Alias for backward compatibility
    DATE_MISMATCH,
    CURRENCY_MISMATCH,
    MISSING_SOURCE_DATA,
    MISSING_RECORD,  // Missing record in target system
    REFERENCE_MISMATCH,  // Reference number mismatch
    INVALID_DATA,
    UNKNOWN
}
