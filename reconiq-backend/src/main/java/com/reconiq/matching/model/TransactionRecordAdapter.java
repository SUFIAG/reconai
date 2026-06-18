package com.reconiq.matching.model;

import com.reconiq.domain.model.transaction.TransactionRecord;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Adapter to make TransactionRecord compatible with TransactionLike interface
 * Allows matching engine to work with domain model without tight coupling
 */
@RequiredArgsConstructor
public class TransactionRecordAdapter implements TransactionLike {

    private final TransactionRecord record;

    @Override
    public String getId() {
        return record.getId().getValue();
    }

    @Override
    public String getSourceSystem() {
        return record.getSource().name();
    }

    @Override
    public BigDecimal getAmount() {
        return record.getAmount().getAmount();
    }

    @Override
    public String getCurrency() {
        return record.getAmount().getCurrency().getCurrencyCode();
    }

    @Override
    public LocalDate getTransactionDate() {
        return record.getTransactionDate();
    }

    @Override
    public String getReference() {
        return record.getReferenceNumber();
    }

    @Override
    public String getDescription() {
        return record.getDescription();
    }

    @Override
    public Long getOrganizationId() {
        // TODO: CRITICAL - Add organizationId to TransactionRecord domain model for proper multi-tenancy
        // For MVP, we use a default organization ID
        // This MUST be fixed before production to prevent cross-tenant data leakage
        return 1L;  // Default organization for MVP
    }

    @Override
    public Long getMatchedTransactionId() {
        if (record.getMatchResult() == null) {
            return null;
        }
        // Extract matched ID from match result
        String targetId = record.getMatchResult().getTargetTransactionId().getValue();
        try {
            return Long.parseLong(targetId);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Get the wrapped domain model
     */
    public TransactionRecord getRecord() {
        return record;
    }

    /**
     * Factory method to wrap a TransactionRecord
     */
    public static TransactionRecordAdapter wrap(TransactionRecord record) {
        return new TransactionRecordAdapter(record);
    }
}

