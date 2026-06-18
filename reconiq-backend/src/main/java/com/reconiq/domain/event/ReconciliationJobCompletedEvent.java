package com.reconiq.domain.event;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event: Reconciliation job completed
 */
@Getter
@Builder
public class ReconciliationJobCompletedEvent implements DomainEvent {
    private final String eventId;
    private final String jobId;
    private final int totalTransactions;
    private final int matchedCount;
    private final int unmatchedCount;
    private final int exceptionsCount;
    private final double matchRate;
    private final LocalDateTime occurredAt;

    @Override
    public String getAggregateId() {
        return jobId;
    }

    @Override
    public String getEventType() {
        return "RECONCILIATION_COMPLETED";
    }

    public static ReconciliationJobCompletedEvent create(
            String jobId,
            int totalTransactions,
            int matchedCount,
            int unmatchedCount,
            int exceptionsCount) {
        double matchRate = totalTransactions > 0 ?
                (matchedCount * 100.0) / totalTransactions : 0.0;

        return ReconciliationJobCompletedEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .jobId(jobId)
                .totalTransactions(totalTransactions)
                .matchedCount(matchedCount)
                .unmatchedCount(unmatchedCount)
                .exceptionsCount(exceptionsCount)
                .matchRate(matchRate)
                .occurredAt(LocalDateTime.now())
                .build();
    }
}