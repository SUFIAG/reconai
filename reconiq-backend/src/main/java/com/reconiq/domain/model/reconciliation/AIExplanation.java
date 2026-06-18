package com.reconiq.domain.model.reconciliation;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public final class AIExplanation {
    private final String cause;
    private final String explanation;
    private final String suggestedAction;
    private final double confidence;  // 0.0 to 1.0
    private final String rawResponse;
    private final LocalDateTime generatedAt;

    public boolean isHighConfidence() {
        return confidence >= 0.8;
    }

    public boolean isMediumConfidence() {
        return confidence >= 0.5 && confidence < 0.8;
    }

    public boolean isLowConfidence() {
        return confidence < 0.5;
    }

    public boolean isReliable() {
        return confidence >= 0.7;
    }
}