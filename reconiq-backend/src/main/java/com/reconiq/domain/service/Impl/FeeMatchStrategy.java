package com.reconiq.domain.service.Impl;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.service.MatchingStrategy;
import com.reconiq.domain.valueobject.Money;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Fee matching: allows for small discrepancies due to fees
 * Accepts differences up to 2% or $5, whichever is greater
 * Priority 2
 */
@Slf4j
@Component
public class FeeMatchStrategy implements MatchingStrategy {

    private static final BigDecimal FEE_PERCENTAGE_THRESHOLD = new BigDecimal("0.02"); // 2%
    private static final BigDecimal FIXED_FEE_THRESHOLD = new BigDecimal("5.00"); // $5

    @Override
    public Optional<MatchResult> match(TransactionRecord source, TransactionRecord target) {
        log.debug("Attempting fee match between {} and {}",
                source.getExternalId(), target.getExternalId());

        // Must be different transactions
        if (source.getId().equals(target.getId())) {
            return Optional.empty();
        }

        // Currency must match
        if (!source.getAmount().getCurrencyCode().equals(target.getAmount().getCurrencyCode())) {
            return Optional.empty();
        }

        // Date should match (or be very close)
        long daysDifference = Math.abs(
                source.getTransactionDate().toEpochDay() - target.getTransactionDate().toEpochDay()
        );
        if (daysDifference > 1) {
            return Optional.empty();
        }

        // Calculate amount difference
        Money difference = source.getAmount().subtract(target.getAmount()).abs();
        BigDecimal differenceAmount = difference.getAmount();

        // Calculate fee threshold (2% of larger amount)
        BigDecimal largerAmount = source.getAmount().getAmount()
                .max(target.getAmount().getAmount());
        BigDecimal percentageThreshold = largerAmount.multiply(FEE_PERCENTAGE_THRESHOLD);

        // Use whichever threshold is larger
        BigDecimal threshold = percentageThreshold.max(FIXED_FEE_THRESHOLD);

        // Check if difference is within threshold
        if (differenceAmount.compareTo(threshold) > 0) {
            return Optional.empty();
        }

        // Calculate confidence score based on how close the amounts are
        double confidenceScore = 1.0 - (differenceAmount.doubleValue() / threshold.doubleValue());
        confidenceScore = Math.max(0.7, Math.min(0.95, confidenceScore)); // Clamp between 0.7 and 0.95

        // Build match result
        MatchResult matchResult = MatchResult.builder()
                .sourceTransactionId(source.getId())
                .targetTransactionId(target.getId())
                .matchType(MatchType.FEE_TOLERANCE)  // FIXED
                .confidenceScore(confidenceScore)
                .amountDifference(difference)
                .dateDifferenceInDays((int) daysDifference)
                .matchReason(String.format("Fee match: amount difference $%.2f within threshold $%.2f",
                        differenceAmount, threshold))
                .matchedAt(LocalDateTime.now())
                .build();

        log.info("Fee match found: {} <-> {} (difference: {}, confidence: {})",
                source.getExternalId(), target.getExternalId(), difference, confidenceScore);
        return Optional.of(matchResult);
    }

    @Override
    public int getPriority() {
        return 2;
    }

    @Override
    public String getStrategyName() {
        return "FEE_MATCH";
    }
}