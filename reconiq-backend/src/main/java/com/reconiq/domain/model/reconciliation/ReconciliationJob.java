package com.reconiq.domain.model.reconciliation;

import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

@Getter
public final class ReconciliationJob {
    private final ReconciliationJobId id;
    private final String fileName;
    private final String uploadedBy;
    private final LocalDateTime startedAt;

    @Setter(AccessLevel.PACKAGE)
    private ReconciliationJobStatus status;

    @Setter(AccessLevel.PACKAGE)
    private Integer totalRecords;

    @Setter(AccessLevel.PACKAGE)
    private Integer processedRecords;

    @Setter(AccessLevel.PACKAGE)
    private Integer matchedRecords;

    @Setter(AccessLevel.PACKAGE)
    private Integer unmatchedRecords;

    @Setter(AccessLevel.PACKAGE)
    private Integer exceptionsCount;

    @Setter(AccessLevel.PACKAGE)
    private String errorMessage;

    @Setter(AccessLevel.PACKAGE)
    private LocalDateTime completedAt;

    private ReconciliationJob(Builder builder) {
        this.id = builder.id != null ? builder.id : ReconciliationJobId.generate();
        this.fileName = builder.fileName;
        this.uploadedBy = builder.uploadedBy;
        this.status = ReconciliationJobStatus.PENDING;
        this.totalRecords = 0;
        this.processedRecords = 0;
        this.matchedRecords = 0;
        this.unmatchedRecords = 0;
        this.exceptionsCount = 0;
        this.startedAt = LocalDateTime.now();

        validate();
    }

    private ReconciliationJob(
            ReconciliationJobId id,
            String fileName,
            String uploadedBy,
            ReconciliationJobStatus status,
            Integer totalRecords,
            Integer processedRecords,
            Integer matchedRecords,
            Integer unmatchedRecords,
            Integer exceptionsCount,
            String errorMessage,
            LocalDateTime startedAt,
            LocalDateTime completedAt
    ) {
        this.id = id;
        this.fileName = fileName;
        this.uploadedBy = uploadedBy;
        this.status = status;
        this.totalRecords = totalRecords;
        this.processedRecords = processedRecords;
        this.matchedRecords = matchedRecords;
        this.unmatchedRecords = unmatchedRecords;
        this.exceptionsCount = exceptionsCount;
        this.errorMessage = errorMessage;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    // ✅ NEW: Factory method for persistence layer (package-private)
    public static ReconciliationJob reconstitute(
            ReconciliationJobId id,
            String fileName,
            String uploadedBy,
            ReconciliationJobStatus status,
            Integer totalRecords,
            Integer processedRecords,
            Integer matchedRecords,
            Integer unmatchedRecords,
            Integer exceptionsCount,
            String errorMessage,
            LocalDateTime startedAt,
            LocalDateTime completedAt
    ) {
        return new ReconciliationJob(
                id, fileName, uploadedBy, status,
                totalRecords, processedRecords, matchedRecords,
                unmatchedRecords, exceptionsCount, errorMessage,
                startedAt, completedAt
        );
    }

    private void validate() {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name is required");
        }
        if (uploadedBy == null || uploadedBy.isBlank()) {
            throw new IllegalArgumentException("Uploaded by is required");
        }
    }

    // Business methods
    public void start(int totalRecords) {
        if (totalRecords < 0) {
            throw new IllegalArgumentException("Total records cannot be negative");
        }
        this.status = ReconciliationJobStatus.PROCESSING;
        this.totalRecords = totalRecords;
    }

    public void complete() {
        this.status = ReconciliationJobStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void fail(String errorMessage) {
        if (errorMessage == null || errorMessage.isBlank()) {
            throw new IllegalArgumentException("Error message is required");
        }
        this.status = ReconciliationJobStatus.FAILED;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = ReconciliationJobStatus.CANCELLED;
        this.completedAt = LocalDateTime.now();
    }

    public void updateProgress(int matched, int unmatched, int exceptions) {
        this.processedRecords = matched + unmatched;
        this.matchedRecords = matched;
        this.unmatchedRecords = unmatched;
        this.exceptionsCount = exceptions;
    }

    public double getMatchRate() {
        if (totalRecords == null || totalRecords == 0) {
            return 0.0;
        }
        return (matchedRecords * 100.0) / totalRecords;
    }

    public double getExceptionRate() {
        if (totalRecords == null || totalRecords == 0) {
            return 0.0;
        }
        return (exceptionsCount * 100.0) / totalRecords;
    }

    public double getProgressPercentage() {
        if (totalRecords == null || totalRecords == 0) {
            return 0.0;
        }
        return (processedRecords * 100.0) / totalRecords;
    }

    public Duration getDuration() {
        LocalDateTime endTime = completedAt != null ? completedAt : LocalDateTime.now();
        return Duration.between(startedAt, endTime);
    }

    public boolean isCompleted() {
        return status == ReconciliationJobStatus.COMPLETED;
    }

    public boolean isFailed() {
        return status == ReconciliationJobStatus.FAILED;
    }

    public boolean isProcessing() {
        return status == ReconciliationJobStatus.PROCESSING;
    }

    public boolean isPending() {
        return status == ReconciliationJobStatus.PENDING;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ReconciliationJobId id;
        private String fileName;
        private String uploadedBy;

        public Builder id(ReconciliationJobId id) {
            this.id = id;
            return this;
        }

        public Builder fileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public Builder uploadedBy(String uploadedBy) {
            this.uploadedBy = uploadedBy;
            return this;
        }

        public ReconciliationJob build() {
            return new ReconciliationJob(this);
        }
    }
}