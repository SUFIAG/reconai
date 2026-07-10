package com.reconiq.application.dto;

import com.reconiq.domain.model.ai.AIInsight;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * AI Insight DTO for API responses
 */
@Builder
public record AIInsightDTO(
    String id,
    String type,
    String title,
    String description,
    int confidence,
    String impact,
    boolean actionable,
    String suggestedAction,
    String relatedEntityId,
    LocalDateTime createdAt
) {
    public static AIInsightDTO from(AIInsight insight) {
        return AIInsightDTO.builder()
            .id(insight.getId())
            .type(insight.getType().name().toLowerCase())
            .title(insight.getTitle())
            .description(insight.getDescription())
            .confidence(insight.getConfidence())
            .impact(insight.getImpact().name().toLowerCase())
            .actionable(insight.isActionable())
            .suggestedAction(insight.getSuggestedAction())
            .relatedEntityId(insight.getRelatedEntityId())
            .createdAt(insight.getCreatedAt())
            .build();
    }
}

