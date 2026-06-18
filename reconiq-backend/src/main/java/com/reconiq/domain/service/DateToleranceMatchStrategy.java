package com.reconiq.domain.service;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.Money;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Optional;

/**
 * Date tolerance matching: exact amount match with date within tolerance
 * Allows up to 3 days difference
 * Priority 3
 */
@Slf4j
@Component
public class DateToleranceMatchStrategy implements MatchingStrategy {

    private static final int DATE_TOLERANCE_DAYS = 3;

    @Override
    public Optional<MatchResult> match(TransactionRecord source, TransactionRecord target) {
        log.debug("Attempting date tolerance match between {} and {}",
                source.getExternalId(), target.getExternalId());

        // Must be different transactions
        if (source.getId().equals(target.getId())) {
            return Optional.empty();
        }

        // Amount must match exactly
        if (source.getAmount().compareTo(target.getAmount()) != 0) {
            return Optional.empty();
        }

        // Currency must match
        if (!source.getAmount().getCurrencyCode().equals(target.getAmount().getCurrencyCode())) {
            return Optional.empty();
        }

        // Calculate date difference
        long daysDifference = Math.abs(
                source.getTransactionDate().toEpochDay() - target.getTransactionDate().toEpochDay()
        );

        // Date must be within tolerance (but not exact - that's handled by ExactMatch)
        if (daysDifference == 0 || daysDifference > DATE_TOLERANCE_DAYS) {
            return Optional.empty();
        }

        // Calculate confidence score based on date proximity
        double confidenceScore = 1.0 - ((double) daysDifference / DATE_TOLERANCE_DAYS * 0.2);
        confidenceScore = Math.max(0.75, Math.min(0.9, confidenceScore));

        // Build match result
        MatchResult matchResult = MatchResult.builder()
                .sourceTransactionId(source.getId())
                .targetTransactionId(target.getId())
                .matchType(MatchType.DATE_TOLERANCE)  // FIXED
                .confidenceScore(confidenceScore)
                .amountDifference(Money.zero(Currency.getInstance(source.getAmount().getCurrencyCode())))
                .dateDifferenceInDays((int) daysDifference)
                .matchReason(String.format("Date tolerance match: exact amount, %d days difference", daysDifference))
                .matchedAt(LocalDateTime.now())
                .build();

        log.info("Date tolerance match found: {} <-> {} ({} days difference, confidence: {})",
                source.getExternalId(), target.getExternalId(), daysDifference, confidenceScore);
        return Optional.of(matchResult);
    }

    @Override
    public int getPriority() {
        return 3;
    }

    @Override
    public String getStrategyName() {
        return "DATE_TOLERANCE_MATCH";
    }
}