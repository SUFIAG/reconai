package com.reconiq.ports.output;

import com.reconiq.domain.event.DomainEvent;

import java.util.List;

/**
 * Output Port: Domain Event Publishing
 * For event-driven architecture and audit trail
 */
public interface DomainEventPublisherPort {

    /**
     * Publish single domain event
     * Must be idempotent
     */
    void publish(DomainEvent event);

    /**
     * Publish multiple events atomically
     */
    void publishAll(List<DomainEvent> events);

    /**
     * Check if event was already published (deduplication)
     */
    boolean wasPublished(String eventId);
}