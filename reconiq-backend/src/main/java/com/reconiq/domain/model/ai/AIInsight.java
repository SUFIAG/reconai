package com.reconiq.domain.model.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * AI Insight Domain Model
 * Represents an AI-generated insight based on reconciliation data analysis
 */
@Getter
@Builder
@AllArgsConstructor
public class AIInsight {
    private final String id;
    private final InsightType type;
    private final String title;
    private final String description;
    private final int confidence; // 0-100
    private final ImpactLevel impact;
    private final boolean actionable;
    private final String suggestedAction;
    private final String relatedEntityId;
    private final LocalDateTime createdAt;

    public enum InsightType {
        PREDICTION,
        ANOMALY,
        SUGGESTION,
        OPTIMIZATION
    }

    public enum ImpactLevel {
        HIGH,
        MEDIUM,
        LOW
    }
}

