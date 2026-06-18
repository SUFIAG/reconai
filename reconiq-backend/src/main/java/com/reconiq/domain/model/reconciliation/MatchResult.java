package com.reconiq.domain.model.reconciliation;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.TransactionId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Match Result Value Object
 * Represents the outcome of a matching operation
 */
@Getter
@Builder
public final class MatchResult {
    private final TransactionId sourceTransactionId;
    private final TransactionId targetTransactionId;
    private final MatchType matchType;
    private final double confidenceScore;  // 0.0 to 1.0
    private final Money amountDifference;
    private final Integer dateDifferenceInDays;
    private final String matchReason;
    private final LocalDateTime matchedAt;

    public boolean isHighConfidence() {
        return confidenceScore >= 0.9;
    }

    public boolean isMediumConfidence() {
        return confidenceScore >= 0.7 && confidenceScore < 0.9;
    }

    public boolean isLowConfidence() {
        return confidenceScore < 0.7;
    }

    public boolean hasAmountDifference() {
        return amountDifference != null && !amountDifference.isZero();
    }

    public boolean isExactMatch() {
        return matchType == MatchType.EXACT;  // FIXED: Changed from EXACT_MATCH
    }
}