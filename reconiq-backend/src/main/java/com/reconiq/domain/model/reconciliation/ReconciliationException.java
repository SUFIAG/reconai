package com.reconiq.domain.model.reconciliation;

import com.reconiq.domain.enums.*;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.TransactionId;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * ReconciliationException - Aggregate Root
 * Represents exceptions found during reconciliation
 * FIXED: Single reconstitute method with correct parameter order
 */
@Getter
public final class ReconciliationException {
    private final ExceptionId id;
    private final TransactionId transactionId;
    private final ExceptionType type;
    private final String description;
    private final Money financialImpact;
    private final LocalDateTime detectedAt;

    @Setter(AccessLevel.PACKAGE)
    private ExceptionSeverity severity;

    @Setter(AccessLevel.PACKAGE)
    private ExceptionStatus status;

    @Setter(AccessLevel.PACKAGE)
    private String assignedTo;

    @Setter(AccessLevel.PACKAGE)
    private String resolutionNotes;

    @Setter(AccessLevel.PACKAGE)
    private AIExplanation aiExplanation;

    @Setter(AccessLevel.PACKAGE)
    private LocalDateTime resolvedAt;

    // Private constructor for builder (new entities)
    private ReconciliationException(Builder builder) {
        this.id = builder.id != null ? builder.id : ExceptionId.generate();
        this.transactionId = builder.transactionId;
        this.type = builder.type;
        this.severity = builder.severity;
        this.description = builder.description;
        this.financialImpact = builder.financialImpact;
        this.status = builder.status != null ? builder.status : ExceptionStatus.OPEN;
        this.assignedTo = builder.assignedTo;
        this.resolutionNotes = builder.resolutionNotes;
        this.detectedAt = builder.detectedAt != null ? builder.detectedAt : LocalDateTime.now();

        validate();
    }

    // Private constructor for reconstitution (from persistence)
    private ReconciliationException(
            ExceptionId id,
            TransactionId transactionId,
            ExceptionType type,
            ExceptionSeverity severity,
            String description,
            Money financialImpact,
            ExceptionStatus status,
            String assignedTo,
            String resolutionNotes,
            AIExplanation aiExplanation,
            LocalDateTime detectedAt,
            LocalDateTime resolvedAt
    ) {
        this.id = id;
        this.transactionId = transactionId;
        this.type = type;
        this.severity = severity;
        this.description = description;
        this.financialImpact = financialImpact;
        this.status = status;
        this.assignedTo = assignedTo;
        this.resolutionNotes = resolutionNotes;
        this.aiExplanation = aiExplanation;
        this.detectedAt = detectedAt;
        this.resolvedAt = resolvedAt;
    }

    /**
     * Factory method for persistence reconstruction
     * NO validation (data already validated when created)
     * FIXED: Single method with correct parameter order (aiExplanation before detectedAt)
     */
    public static ReconciliationException reconstitute(
            ExceptionId id,
            TransactionId transactionId,
            ExceptionType type,
            ExceptionSeverity severity,
            String description,
            Money financialImpact,
            ExceptionStatus status,
            String assignedTo,
            String resolutionNotes,
            AIExplanation aiExplanation,        // FIXED: AIExplanation here
            LocalDateTime detectedAt,            // FIXED: LocalDateTime here
            LocalDateTime resolvedAt
    ) {
        return new ReconciliationException(
                id,
                transactionId,
                type,
                severity,
                description,
                financialImpact,
                status,
                assignedTo,
                resolutionNotes,
                aiExplanation,
                detectedAt,
                resolvedAt
        );
    }

    private void validate() {
        if (transactionId == null) {
            throw new IllegalArgumentException("Transaction ID is required");
        }
        if (type == null) {
            throw new IllegalArgumentException("Exception type is required");
        }
        if (severity == null) {
            throw new IllegalArgumentException("Severity is required");
        }
    }

    // Business methods
    public void assignTo(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        this.assignedTo = userId;
        this.status = ExceptionStatus.IN_PROGRESS;
    }

    public void resolve(String notes) {
        this.resolutionNotes = notes;
        this.status = ExceptionStatus.RESOLVED;
        this.resolvedAt = LocalDateTime.now();
    }

    public void dismiss(String notes) {
        this.resolutionNotes = notes;
        this.status = ExceptionStatus.DISMISSED;
        this.resolvedAt = LocalDateTime.now();
    }

    public void escalate() {
        this.status = ExceptionStatus.ESCALATED;
        if (this.severity != ExceptionSeverity.CRITICAL) {
            int nextIndex = Math.min(
                    this.severity.ordinal() + 1,
                    ExceptionSeverity.CRITICAL.ordinal()
            );
            this.severity = ExceptionSeverity.values()[nextIndex];
        }
    }

    public void addComment(String comment) {
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Comment cannot be null or empty");
        }
        String existing = this.resolutionNotes != null ? this.resolutionNotes : "";
        this.resolutionNotes = existing.isEmpty() ? comment : existing + "\n" + comment;
    }

    public void attachAIExplanation(AIExplanation explanation) {
        if (explanation == null) {
            throw new IllegalArgumentException("AI explanation cannot be null");
        }
        this.aiExplanation = explanation;
    }

    public boolean isOpen() {
        return status == ExceptionStatus.OPEN;
    }

    public boolean isResolved() {
        return status == ExceptionStatus.RESOLVED;
    }

    public boolean isInProgress() {
        return status == ExceptionStatus.IN_PROGRESS;
    }

    public boolean isCritical() {
        return severity == ExceptionSeverity.CRITICAL;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ExceptionId id;
        private TransactionId transactionId;
        private ExceptionType type;
        private ExceptionSeverity severity;
        private String description;
        private Money financialImpact;
        private ExceptionStatus status;
        private String assignedTo;
        private String resolutionNotes;
        private LocalDateTime detectedAt;

        public Builder id(ExceptionId id) {
            this.id = id;
            return this;
        }

        public Builder transactionId(TransactionId transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public Builder type(ExceptionType type) {
            this.type = type;
            return this;
        }

        public Builder severity(ExceptionSeverity severity) {
            this.severity = severity;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder financialImpact(Money financialImpact) {
            this.financialImpact = financialImpact;
            return this;
        }

        public Builder status(ExceptionStatus status) {
            this.status = status;
            return this;
        }

        public Builder assignedTo(String assignedTo) {
            this.assignedTo = assignedTo;
            return this;
        }

        public Builder resolutionNotes(String resolutionNotes) {
            this.resolutionNotes = resolutionNotes;
            return this;
        }

        public Builder detectedAt(LocalDateTime detectedAt) {
            this.detectedAt = detectedAt;
            return this;
        }

        public ReconciliationException build() {
            return new ReconciliationException(this);
        }
    }
}