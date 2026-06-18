package com.reconiq.matching.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Interface for transaction data needed by matching engine
 * Allows matching engine to work with different transaction representations
 */
public interface TransactionLike {
    
    /**
     * Get unique transaction identifier
     */
    String getId();
    
    /**
     * Get source system name (e.g., "BANK", "ERP")
     */
    String getSourceSystem();
    
    /**
     * Get transaction amount
     */
    BigDecimal getAmount();
    
    /**
     * Get currency code (e.g., "USD", "EUR")
     */
    String getCurrency();
    
    /**
     * Get transaction date
     */
    LocalDate getTransactionDate();
    
    /**
     * Get reference number (optional)
     */
    String getReference();
    
    /**
     * Get transaction description (optional)
     */
    String getDescription();
    
    /**
     * Get organization ID for multi-tenant filtering
     */
    Long getOrganizationId();
    
    /**
     * Get ID of matched transaction (null if not matched)
     */
    Long getMatchedTransactionId();
}
