package com.reconiq.domain.service;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.Money;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Fuzzy matching: combines date tolerance and fee tolerance
 * Last resort matching strategy with lower confidence
 * Priority 4 (lowest)
 */
@Slf4j
@Component
public class FuzzyMatchStrategy implements MatchingStrategy {

    private static final int DATE_TOLERANCE_DAYS = 5;
    private static final BigDecimal AMOUNT_TOLERANCE_PERCENTAGE = new BigDecimal("0.05"); // 5%

    @Override
    public Optional<MatchResult> match(TransactionRecord source, TransactionRecord target) {
        log.debug("Attempting fuzzy match between {} and {}",
                source.getExternalId(), target.getExternalId());

        // Must be different transactions
        if (source.getId().equals(target.getId())) {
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

        if (daysDifference > DATE_TOLERANCE_DAYS) {
            return Optional.empty();
        }

        // Calculate amount difference
        Money difference = source.getAmount().subtract(target.getAmount()).abs();
        BigDecimal differenceAmount = difference.getAmount();

        // Calculate threshold (5% of larger amount)
        BigDecimal largerAmount = source.getAmount().getAmount()
                .max(target.getAmount().getAmount());
        BigDecimal threshold = largerAmount.multiply(AMOUNT_TOLERANCE_PERCENTAGE);

        // Check if difference is within threshold
        if (differenceAmount.compareTo(threshold) > 0) {
            return Optional.empty();
        }

        // Calculate confidence score based on both date and amount proximity
        double dateScore = 1.0 - ((double) daysDifference / DATE_TOLERANCE_DAYS);
        double amountScore = 1.0 - (differenceAmount.doubleValue() / threshold.doubleValue());
        double confidenceScore = (dateScore + amountScore) / 2 * 0.8; // Max 0.8 for fuzzy match
        confidenceScore = Math.max(0.5, Math.min(0.8, confidenceScore));

        // Build match result
        MatchResult matchResult = MatchResult.builder()
                .sourceTransactionId(source.getId())
                .targetTransactionId(target.getId())
                .matchType(MatchType.FUZZY)  // FIXED
                .confidenceScore(confidenceScore)
                .amountDifference(difference)
                .dateDifferenceInDays((int) daysDifference)
                .matchReason(String.format("Fuzzy match: %d days and $%.2f amount difference",
                        daysDifference, differenceAmount))
                .matchedAt(LocalDateTime.now())
                .build();

        log.info("Fuzzy match found: {} <-> {} (confidence: {})",
                source.getExternalId(), target.getExternalId(), confidenceScore);
        return Optional.of(matchResult);
    }

    @Override
    public int getPriority() {
        return 4; // Lowest priority
    }

    @Override
    public String getStrategyName() {
        return "FUZZY_MATCH";
    }
}