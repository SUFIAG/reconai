package com.reconiq.adapters.output.persistence.entity;

import com.reconiq.domain.enums.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reconciliation_exceptions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReconciliationExceptionEntity {

    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "transaction_id", nullable = false, length = 36)
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private ExceptionType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false, length = 50)
    private ExceptionSeverity severity;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "financial_impact", precision = 19, scale = 4)
    private BigDecimal financialImpact;

    @Column(name = "financial_impact_currency", length = 3)
    private String financialImpactCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ExceptionStatus status;

    @Column(name = "assigned_to")
    private String assignedTo;

    @Column(name = "resolution_notes", length = 2000)
    private String resolutionNotes;

    @Column(name = "ai_cause", length = 500)
    private String aiCause;

    @Column(name = "ai_explanation", length = 2000)
    private String aiExplanation;

    @Column(name = "ai_suggested_action", length = 1000)
    private String aiSuggestedAction;

    @Column(name = "ai_confidence")
    private Double aiConfidence;

    @Column(name = "ai_generated_at")
    private LocalDateTime aiGeneratedAt;

    @Column(name = "detected_at", nullable = false, updatable = false)
    private LocalDateTime detectedAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    @PrePersist
    protected void onCreate() {
        if (detectedAt == null) {
            detectedAt = LocalDateTime.now();
        }
    }
}