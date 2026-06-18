package com.reconiq.domain.model.transaction;

import com.reconiq.domain.enums.*;
import com.reconiq.domain.event.DomainEvent;
import com.reconiq.domain.event.TransactionMatchedEvent;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.TransactionId;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * TransactionRecord - Aggregate Root
 * Represents a financial transaction with full audit trail
 * IMMUTABLE after creation (except status transitions)
 *
 * MEMORY OPTIMIZATION:
 * - Lazy initialization of domain events list
 * - No unnecessary object retention
 */
@Getter
public final class TransactionRecord {
    // Identity
    private final TransactionId id;
    private final IdempotencyKey idempotencyKey;
    private final String externalId;

    // Transaction Details
    private final TransactionType type;
    private final TransactionSource source;
    private final Money amount;
    private final LocalDate transactionDate;
    private final String description;
    private final String referenceNumber;

    // State Management
    @Setter(AccessLevel.PRIVATE)
    private TransactionStatus status;

    @Setter(AccessLevel.PRIVATE)
    private MatchResult matchResult;

    // Audit Trail
    private final LocalDateTime createdAt;

    @Setter(AccessLevel.PRIVATE)
    private LocalDateTime updatedAt;

    private final String createdBy;

    // MEMORY OPTIMIZATION: Lazy initialization of events list
    private List<DomainEvent> domainEvents;

    // Private constructor for builder (new transactions)
    private TransactionRecord(Builder builder) {
        this.id = builder.id != null ? builder.id : TransactionId.generate();
        this.idempotencyKey = builder.idempotencyKey != null ?
                builder.idempotencyKey : IdempotencyKey.generate();
        this.externalId = builder.externalId;
        this.type = builder.type;
        this.source = builder.source;
        this.amount = builder.amount;
        this.transactionDate = builder.transactionDate;
        this.description = builder.description;
        this.referenceNumber = builder.referenceNumber;
        this.status = builder.status != null ? builder.status : TransactionStatus.PENDING;
        this.createdAt = builder.createdAt != null ? builder.createdAt : LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.createdBy = builder.createdBy != null ? builder.createdBy : "SYSTEM";

        validate();
    }

    // Reconstitution constructor (for persistence layer)
    private TransactionRecord(
            TransactionId id,
            IdempotencyKey idempotencyKey,
            String externalId,
            TransactionType type,
            TransactionSource source,
            Money amount,
            LocalDate transactionDate,
            String description,
            String referenceNumber,
            TransactionStatus status,
            MatchResult matchResult,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String createdBy
    ) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.externalId = externalId;
        this.type = type;
        this.source = source;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
        this.referenceNumber = referenceNumber;
        this.status = status;
        this.matchResult = matchResult;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        // Domain events not needed for reconstituted objects
    }

    /**
     * Factory method for persistence reconstruction
     * NO validation (data already validated when created)
     */
    public static TransactionRecord reconstitute(
            TransactionId id,
            IdempotencyKey idempotencyKey,
            String externalId,
            TransactionType type,
            TransactionSource source,
            Money amount,
            LocalDate transactionDate,
            String description,
            String referenceNumber,
            TransactionStatus status,
            MatchResult matchResult,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String createdBy
    ) {
        return new TransactionRecord(
                id, idempotencyKey, externalId, type, source, amount,
                transactionDate, description, referenceNumber, status,
                matchResult, createdAt, updatedAt, createdBy
        );
    }

    private void validate() {
        if (externalId == null || externalId.isBlank()) {
            throw new IllegalArgumentException("External ID is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required");
        }
        if (source == null) {
            throw new IllegalArgumentException("Transaction source is required");
        }
        if (amount == null) {
            throw new IllegalArgumentException("Amount is required");
        }
        if (transactionDate == null) {
            throw new IllegalArgumentException("Transaction date is required");
        }
        if (transactionDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Transaction date cannot be in the future");
        }
    }

    // ============================================
    // BUSINESS METHODS (State Transitions)
    // ============================================

    /**
     * Mark transaction as matched
     * Emits TransactionMatchedEvent for audit trail
     */
    public void markAsMatched(MatchResult matchResult, String matchedBy) {
        if (matchResult == null) {
            throw new IllegalArgumentException("Match result cannot be null");
        }
        if (this.status == TransactionStatus.MATCHED) {
            throw new IllegalStateException("Transaction already matched");
        }

        this.matchResult = matchResult;
        this.status = TransactionStatus.MATCHED;
        this.updatedAt = LocalDateTime.now();

        // Emit domain event
        registerEvent(TransactionMatchedEvent.create(
                this.id.getValue(),
                matchResult.getTargetTransactionId().getValue(),
                matchResult.getMatchType(),
                matchResult.getConfidenceScore(),
                matchedBy
        ));
    }

    /**
     * Mark transaction as unmatched
     * Idempotent operation
     */
    public void markAsUnmatched() {
        if (this.status == TransactionStatus.UNMATCHED) {
            return;  // Already unmatched - idempotent
        }

        this.matchResult = null;
        this.status = TransactionStatus.UNMATCHED;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Mark transaction as having an exception
     */
    public void markAsException() {
        this.status = TransactionStatus.EXCEPTION;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Mark exception as resolved
     */
    public void markAsResolved() {
        if (this.status != TransactionStatus.EXCEPTION) {
            throw new IllegalStateException("Cannot resolve non-exception transaction");
        }

        this.status = TransactionStatus.RESOLVED;
        this.updatedAt = LocalDateTime.now();
    }

    // ============================================
    // QUERY METHODS
    // ============================================

    public boolean isMatched() {
        return status == TransactionStatus.MATCHED;
    }

    public boolean hasException() {
        return status == TransactionStatus.EXCEPTION;
    }

    public boolean isPending() {
        return status == TransactionStatus.PENDING;
    }

    public boolean canBeMatched() {
        return status == TransactionStatus.PENDING || status == TransactionStatus.UNMATCHED;
    }

    // ============================================
    // DOMAIN EVENTS (Memory Optimized)
    // ============================================

    private void registerEvent(DomainEvent event) {
        if (domainEvents == null) {
            domainEvents = new ArrayList<>();
        }
        domainEvents.add(event);
    }

    /**
     * Get domain events and clear them
     * Used by infrastructure to publish events
     */
    public List<DomainEvent> pullDomainEvents() {
        if (domainEvents == null || domainEvents.isEmpty()) {
            return Collections.emptyList();
        }
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }

    public List<DomainEvent> getDomainEvents() {
        if (domainEvents == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        if (domainEvents != null) {
            domainEvents.clear();
        }
    }

    // ============================================
    // BUILDER PATTERN
    // ============================================

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private TransactionId id;
        private IdempotencyKey idempotencyKey;
        private String externalId;
        private TransactionType type;
        private TransactionSource source;
        private Money amount;
        private LocalDate transactionDate;
        private String description;
        private String referenceNumber;
        private TransactionStatus status;
        private LocalDateTime createdAt;
        private String createdBy;

        public Builder id(TransactionId id) {
            this.id = id;
            return this;
        }

        public Builder idempotencyKey(IdempotencyKey idempotencyKey) {
            this.idempotencyKey = idempotencyKey;
            return this;
        }

        public Builder externalId(String externalId) {
            this.externalId = externalId;
            return this;
        }

        public Builder type(TransactionType type) {
            this.type = type;
            return this;
        }

        public Builder source(TransactionSource source) {
            this.source = source;
            return this;
        }

        public Builder amount(Money amount) {
            this.amount = amount;
            return this;
        }

        public Builder transactionDate(LocalDate transactionDate) {
            this.transactionDate = transactionDate;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder referenceNumber(String referenceNumber) {
            this.referenceNumber = referenceNumber;
            return this;
        }

        public Builder status(TransactionStatus status) {
            this.status = status;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public TransactionRecord build() {
            return new TransactionRecord(this);
        }
    }
}