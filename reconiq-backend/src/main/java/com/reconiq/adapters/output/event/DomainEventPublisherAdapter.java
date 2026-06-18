package com.reconiq.adapters.output.event;

import com.reconiq.domain.event.DomainEvent;
import com.reconiq.ports.output.DomainEventPublisherPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PHASE 5: Domain Event Publisher Adapter
 * Publishes domain events via Spring's ApplicationEventPublisher
 *
 * FEATURES:
 * - Event deduplication
 * - Idempotent publishing
 * - Async event processing support
 */
@Slf4j
@Component
public class DomainEventPublisherAdapter implements DomainEventPublisherPort {

    private final ApplicationEventPublisher applicationEventPublisher;
    private final Set<String> publishedEventIds = ConcurrentHashMap.newKeySet();

    public DomainEventPublisherAdapter(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(DomainEvent event) {
        if (event == null) {
            log.warn("Attempted to publish null event");
            return;
        }

        // Idempotency check
        if (wasPublished(event.getEventId())) {
            log.debug("Event {} already published, skipping", event.getEventId());
            return;
        }

        try {
            log.debug("Publishing domain event: {} [{}]",
                    event.getEventType(), event.getEventId());

            applicationEventPublisher.publishEvent(event);
            publishedEventIds.add(event.getEventId());

            log.info("Domain event published: {} [aggregate: {}]",
                    event.getEventType(), event.getAggregateId());

        } catch (Exception e) {
            log.error("Failed to publish domain event: {} [{}]",
                    event.getEventType(), event.getEventId(), e);
            // Don't rethrow - event publishing failures should not break main flow
        }
    }

    @Override
    public void publishAll(List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }

        log.debug("Publishing {} domain events", events.size());
        events.forEach(this::publish);
    }

    @Override
    public boolean wasPublished(String eventId) {
        return publishedEventIds.contains(eventId);
    }

    /**
     * Clear published events cache (for testing or periodic cleanup)
     */
    public void clearPublishedEvents() {
        int size = publishedEventIds.size();
        publishedEventIds.clear();
        log.info("Cleared {} published event IDs from cache", size);
    }
}