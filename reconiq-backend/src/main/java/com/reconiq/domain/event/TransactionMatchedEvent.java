package com.reconiq.domain.event;

import com.reconiq.domain.enums.MatchType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event: Transaction was successfully matched
 * Used for audit trail and eventual consistency
 */
@Getter
@Builder
public class TransactionMatchedEvent implements DomainEvent {
    private final String eventId;
    private final String sourceTransactionId;
    private final String targetTransactionId;
    private final MatchType matchType;
    private final double confidenceScore;
    private final LocalDateTime occurredAt;
    private final String matchedBy;  // System or User ID

    @Override
    public String getAggregateId() {
        return sourceTransactionId;
    }

    @Override
    public String getEventType() {
        return "TRANSACTION_MATCHED";
    }

    public static TransactionMatchedEvent create(
            String sourceTransactionId,
            String targetTransactionId,
            MatchType matchType,
            double confidenceScore,
            String matchedBy) {
        return TransactionMatchedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .sourceTransactionId(sourceTransactionId)
                .targetTransactionId(targetTransactionId)
                .matchType(matchType)
                .confidenceScore(confidenceScore)
                .occurredAt(LocalDateTime.now())
                .matchedBy(matchedBy)
                .build();
    }
}