package com.reconiq.ports.input;

import com.reconiq.domain.model.ai.AIInsight;

import java.util.List;

/**
 * AI Intelligence Use Case Port
 * Defines operations for AI-powered insights and analytics
 */
public interface AIIntelligenceUseCase {

    /**
     * Generate AI insights based on current reconciliation data
     */
    List<AIInsight> generateInsights();

    /**
     * Get predictive analytics
     */
    PredictiveAnalytics getPredictiveAnalytics();

    /**
     * Get AI performance metrics
     */
    AIMetrics getAIMetrics();

    /**
     * Chat with AI assistant
     */
    ChatResponse chat(String message, String conversationId);

    // DTOs
    record PredictiveAnalytics(
        ExceptionForecast exceptionForecast,
        VolumeForecast volumeForecast,
        int riskScore,
        List<Anomaly> anomalies
    ) {}

    record ExceptionForecast(Long tomorrow, Long nextWeek, String trend) {}
    record VolumeForecast(Long tomorrow, Long nextWeek, int confidence) {}
    record Anomaly(String type, String description, String severity) {}

    record AIMetrics(
        int accuracyRate,
        int autoResolutionRate,
        int timeSaved,
        int confidenceAverage
    ) {}

    record ChatResponse(
        String id,
        String role,
        String content,
        String timestamp,
        List<String> suggestions
    ) {}
}

