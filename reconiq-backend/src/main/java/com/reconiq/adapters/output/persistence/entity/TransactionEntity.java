package com.reconiq.adapters.output.persistence.entity;

import com.reconiq.domain.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * PHASE 5: Transaction JPA Entity
 * Enhanced with idempotency key, audit fields, and indexes
 */
@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_transaction_external_id", columnList = "external_id", unique = true),
        @Index(name = "idx_transaction_idempotency_key", columnList = "idempotency_key", unique = true),
        @Index(name = "idx_transaction_status", columnList = "status"),
        @Index(name = "idx_transaction_date", columnList = "transaction_date"),
        @Index(name = "idx_transaction_source", columnList = "source")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 255)
    private String idempotencyKey;

    @Column(name = "external_id", nullable = false, unique = true, length = 255)
    private String externalId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 50)
    private TransactionSource source;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "reference_number", length = 255)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private TransactionStatus status;

    // Match result (if matched)
    @Column(name = "matched_transaction_id", length = 36)
    private String matchedTransactionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_type", length = 50)
    private MatchType matchType;

    @Column(name = "match_confidence_score")
    private Double matchConfidenceScore;

    @Column(name = "match_reason", length = 500)
    private String matchReason;

    @Column(name = "matched_at")
    private LocalDateTime matchedAt;

    // Audit fields
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", nullable = false, length = 100)
    private String createdBy;
}