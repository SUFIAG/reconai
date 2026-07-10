package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.AIInsightDTO;
import com.reconiq.ports.input.AIIntelligenceUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * AI Intelligence REST Controller
 * Adapter layer - exposes AI features via REST API
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Tag(name = "AI Intelligence", description = "AI-powered insights and automation")
public class AIIntelligenceController {

    private final AIIntelligenceUseCase aiIntelligenceUseCase;

    @GetMapping("/insights")
    @Operation(summary = "Get AI insights", description = "Get AI-powered insights based on real data analysis")
    public ResponseEntity<List<AIInsightDTO>> getInsights() {
        log.debug("REST: Getting AI insights");

        List<AIInsightDTO> insights = aiIntelligenceUseCase.generateInsights()
            .stream()
            .map(AIInsightDTO::from)
            .collect(Collectors.toList());

        return ResponseEntity.ok(insights);
    }

    @GetMapping("/analytics/predictive")
    @Operation(summary = "Get predictive analytics", description = "Get AI predictions and forecasts")
    public ResponseEntity<AIIntelligenceUseCase.PredictiveAnalytics> getPredictiveAnalytics() {
        log.debug("REST: Getting predictive analytics");
        return ResponseEntity.ok(aiIntelligenceUseCase.getPredictiveAnalytics());
    }

    @GetMapping("/metrics")
    @Operation(summary = "Get AI metrics", description = "Get AI performance metrics")
    public ResponseEntity<AIIntelligenceUseCase.AIMetrics> getAIMetrics() {
        log.debug("REST: Getting AI metrics");
        return ResponseEntity.ok(aiIntelligenceUseCase.getAIMetrics());
    }

    @PostMapping("/chat")
    @Operation(summary = "Chat with AI", description = "Chat with AI assistant using natural language")
    public ResponseEntity<AIIntelligenceUseCase.ChatResponse> chat(@RequestBody ChatRequest request) {
        log.debug("REST: Processing AI chat request");
        return ResponseEntity.ok(aiIntelligenceUseCase.chat(request.message(), request.conversationId()));
    }

    // Request DTO
    public record ChatRequest(String message, String conversationId) {}
}

