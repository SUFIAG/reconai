package com.reconiq.domain.enums;

public enum TransactionSource {
    // Standard sources
    GATEWAY,  // Added for backward compatibility
    PAYMENT_GATEWAY,
    BANK_STATEMENT,
    INTERNAL_LEDGER,
    THIRD_PARTY_PROCESSOR,
    MANUAL_ENTRY,
    ACCOUNTING,  // Added for accounting system integration

    // Legacy/Test sources (for backward compatibility)
    BANK_A,
    BANK_B,
    ERP_SYSTEM,
    CRM_SYSTEM
}
