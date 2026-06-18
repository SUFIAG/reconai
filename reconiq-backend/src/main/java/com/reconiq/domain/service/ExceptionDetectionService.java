package com.reconiq.domain.service;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionType;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.Money;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * PHASE 9: Exception Detection Service
 * Automatically detects and categorizes reconciliation exceptions
 * PURE DOMAIN SERVICE - No Spring dependencies
 */
@Slf4j
public class ExceptionDetectionService {

    /**
     * Detect missing settlements (transactions in source but not in target)
     */
    public List<ReconciliationException> detectMissingSettlements(
            List<TransactionRecord> sourceTransactions,
            List<TransactionRecord> matchedTransactions) {

        log.debug("Detecting missing settlements...");

        List<ReconciliationException> exceptions = new ArrayList<>();

        // Create set of matched transaction IDs for quick lookup
        var matchedIds = matchedTransactions.stream()
                .map(t -> t.getId().getValue())
                .collect(Collectors.toSet());

        // Find unmatched source transactions
        for (TransactionRecord source : sourceTransactions) {
            if (!matchedIds.contains(source.getId().getValue())) {
                ExceptionSeverity severity = determineSeverity(source.getAmount());

                ReconciliationException exception = ReconciliationException.builder()
                        .transactionId(source.getId())
                        .type(ExceptionType.MISSING_SETTLEMENT)
                        .severity(severity)
                        .description(String.format(
                                "Transaction %s has no matching settlement. Amount: %s",
                                source.getExternalId(),
                                source.getAmount()
                        ))
                        .financialImpact(source.getAmount())
                        .build();

                exceptions.add(exception);
            }
        }

        log.info("Detected {} missing settlements", exceptions.size());
        return exceptions;
    }

    /**
     * Detect duplicate transactions (same transaction appears multiple times)
     */
    public List<ReconciliationException> detectDuplicates(List<TransactionRecord> transactions) {
        log.debug("Detecting duplicate transactions...");

        List<ReconciliationException> exceptions = new ArrayList<>();

        // Group by external ID and find duplicates
        Map<String, List<TransactionRecord>> groupedByExternalId = transactions.stream()
                .collect(Collectors.groupingBy(TransactionRecord::getExternalId));

        for (Map.Entry<String, List<TransactionRecord>> entry : groupedByExternalId.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<TransactionRecord> duplicates = entry.getValue();

                for (TransactionRecord duplicate : duplicates) {
                    ReconciliationException exception = ReconciliationException.builder()
                            .transactionId(duplicate.getId())
                            .type(ExceptionType.DUPLICATE_TRANSACTION)
                            .severity(ExceptionSeverity.HIGH)
                            .description(String.format(
                                    "Duplicate transaction detected: %s appears %d times",
                                    duplicate.getExternalId(),
                                    duplicates.size()
                            ))
                            .financialImpact(duplicate.getAmount())
                            .build();

                    exceptions.add(exception);
                }
            }
        }

        log.info("Detected {} duplicate transactions", exceptions.size());
        return exceptions;
    }

    /**
     * Detect amount mismatches (matched but amounts don't align)
     */
    public ReconciliationException detectAmountMismatch(
            TransactionRecord source,
            TransactionRecord target,
            Money difference) {

        ExceptionSeverity severity = determineSeverity(difference);

        return ReconciliationException.builder()
                .transactionId(source.getId())
                .type(ExceptionType.AMOUNT_MISMATCH)
                .severity(severity)
                .description(String.format(
                        "Amount mismatch between %s and %s. Difference: %s",
                        source.getExternalId(),
                        target.getExternalId(),
                        difference
                ))
                .financialImpact(difference)
                .build();
    }

    /**
     * Detect date mismatches
     */
    public ReconciliationException detectDateMismatch(
            TransactionRecord source,
            TransactionRecord target,
            int daysDifference) {

        ExceptionSeverity severity = daysDifference > 7 ? ExceptionSeverity.HIGH : ExceptionSeverity.MEDIUM;

        return ReconciliationException.builder()
                .transactionId(source.getId())
                .type(ExceptionType.DATE_MISMATCH)
                .severity(severity)
                .description(String.format(
                        "Date mismatch between %s and %s. Difference: %d days",
                        source.getExternalId(),
                        target.getExternalId(),
                        daysDifference
                ))
                .financialImpact(source.getAmount())
                .build();
    }

    /**
     * Determine exception severity based on financial impact
     */
    private ExceptionSeverity determineSeverity(Money amount) {
        if (amount == null) {
            return ExceptionSeverity.LOW;
        }

        double value = amount.getAmount().abs().doubleValue();

        if (value >= 10000) {
            return ExceptionSeverity.CRITICAL;
        } else if (value >= 1000) {
            return ExceptionSeverity.HIGH;
        } else if (value >= 100) {
            return ExceptionSeverity.MEDIUM;
        } else {
            return ExceptionSeverity.LOW;
        }
    }
}