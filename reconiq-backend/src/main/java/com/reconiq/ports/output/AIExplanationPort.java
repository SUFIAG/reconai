package com.reconiq.ports.output;

import com.reconiq.domain.model.reconciliation.AIExplanation;
import com.reconiq.domain.model.reconciliation.ReconciliationException;

/**
 * Output Port: AI Service Integration
 * Anti-corruption layer for LLM providers
 */
public interface AIExplanationPort {

    /**
     * Generate AI explanation for exception
     * May involve external API call
     * @throws AIServiceException if service unavailable
     */
    AIExplanation generateExplanation(ReconciliationException exception);

    /**
     * Generate explanation from raw prompt
     */
    AIExplanation generateExplanation(String prompt);

    /**
     * Check if AI service is available
     */
    boolean isAvailable();

    /**
     * Get service health status
     */
    AIServiceHealth getHealthStatus();

    record AIServiceHealth(
            boolean available,
            String provider,
            String model,
            long averageResponseTimeMs,
            int requestsInLastMinute
    ) {}
}