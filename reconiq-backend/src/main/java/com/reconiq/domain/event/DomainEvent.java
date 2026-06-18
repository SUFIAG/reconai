package com.reconiq.domain.event;

import java.time.LocalDateTime;

/**
 * Base interface for all domain events
 * Events represent things that have happened in the domain
 */
public interface DomainEvent {
    String getEventId();
    LocalDateTime getOccurredAt();
    String getAggregateId();
    String getEventType();
}