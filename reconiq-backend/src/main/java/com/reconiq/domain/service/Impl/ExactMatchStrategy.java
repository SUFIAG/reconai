package com.reconiq.domain.service.Impl;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.service.MatchingStrategy;
import com.reconiq.domain.valueobject.Money;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Optional;

/**
 * Exact matching: amount, date, and reference must match perfectly
 * Priority 1 (highest)
 */
@Slf4j
@Component
public class ExactMatchStrategy implements MatchingStrategy {

    @Override
    public Optional<MatchResult> match(TransactionRecord source, TransactionRecord target) {
        log.debug("Attempting exact match between {} and {}",
                source.getExternalId(), target.getExternalId());

        // Must be different transactions
        if (source.getId().equals(target.getId())) {
            return Optional.empty();
        }

        //Amount must match exactly
        if (source.getAmount().compareTo(target.getAmount()) != 0) {
            return Optional.empty();
        }

        // Currency must match
        if (!source.getAmount().getCurrencyCode().equals(target.getAmount().getCurrencyCode())) {
            return Optional.empty();
        }

        // Date must match
        if (!source.getTransactionDate().equals(target.getTransactionDate())) {
            return Optional.empty();
        }

        // If reference numbers exist, they should match
        if (source.getReferenceNumber() != null && target.getReferenceNumber() != null) {
            if (!source.getReferenceNumber().equals(target.getReferenceNumber())) {
                return Optional.empty();
            }
        }

        // Build match result
        MatchResult matchResult = MatchResult.builder()
                .sourceTransactionId(source.getId())
                .targetTransactionId(target.getId())
                .matchType(MatchType.EXACT)  // FIXED
                .confidenceScore(1.0)
                .amountDifference(Money.zero(Currency.getInstance(source.getAmount().getCurrencyCode())))
                .dateDifferenceInDays(0)
                .matchReason("Exact match: amount, date, and reference match perfectly")
                .matchedAt(LocalDateTime.now())
                .build();

        log.info("Exact match found: {} <-> {}", source.getExternalId(), target.getExternalId());
        return Optional.of(matchResult);
    }

    @Override
    public int getPriority() {
        return 1; // Highest priority
    }

    @Override
    public String getStrategyName() {
        return "EXACT_MATCH";
    }
}