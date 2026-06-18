package com.reconiq.adapters.output.persistence.entity;

import com.reconiq.domain.enums.ReconciliationJobStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * PHASE 5: Reconciliation Job JPA Entity
 * Enhanced with idempotency support
 */
@Entity
@Table(name = "reconciliation_jobs", indexes = {
        @Index(name = "idx_job_status", columnList = "status"),
        @Index(name = "idx_job_uploaded_by", columnList = "uploaded_by"),
        @Index(name = "idx_job_started_at", columnList = "started_at"),
        @Index(name = "idx_job_idempotency_key", columnList = "idempotency_key", unique = true)
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationJobEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "idempotency_key", unique = true, length = 255)
    private String idempotencyKey;

    @Column(name = "file_name", nullable = false, length = 500)
    private String fileName;

    @Column(name = "uploaded_by", nullable = false, length = 100)
    private String uploadedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ReconciliationJobStatus status;

    @Column(name = "total_records")
    private Integer totalRecords;

    @Column(name = "processed_records")
    private Integer processedRecords;

    @Column(name = "matched_records")
    private Integer matchedRecords;

    @Column(name = "unmatched_records")
    private Integer unmatchedRecords;

    @Column(name = "exceptions_count")
    private Integer exceptionsCount;

    @Column(name = "error_message", length = 2000)
    private String errorMessage;

    @CreatedDate
    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}