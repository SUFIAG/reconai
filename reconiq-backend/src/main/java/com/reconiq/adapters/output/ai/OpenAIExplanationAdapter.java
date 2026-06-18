package com.reconiq.adapters.output.ai;

import com.reconiq.config.properties.AIProperties;
import com.reconiq.domain.model.reconciliation.AIExplanation;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.ports.output.AIExplanationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * OpenAI-powered AI explanation adapter with retry logic
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "reconiq.ai", name = "provider", havingValue = "openai")
public class OpenAIExplanationAdapter implements AIExplanationPort {

    private final AIProperties aiProperties;
    private final RestTemplate restTemplate;
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";

    // Metrics for health status
    private final AtomicInteger requestsInLastMinute = new AtomicInteger(0);
    private final AtomicLong totalResponseTime = new AtomicLong(0);
    private final AtomicInteger totalRequests = new AtomicInteger(0);

    @Override
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public AIExplanation generateExplanation(ReconciliationException exception) {
        log.info("Generating AI explanation for exception: {}", exception.getId().getValue());

        try {
            String prompt = buildPromptFromException(exception);
            return generateExplanationInternal(prompt);
        } catch (Exception e) {
            log.error("Failed to generate AI explanation", e);
            return createFallbackExplanation(exception);
        }
    }

    @Override
    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public AIExplanation generateExplanation(String prompt) {
        log.info("Generating AI explanation from custom prompt");

        try {
            return generateExplanationInternal(prompt);
        } catch (Exception e) {
            log.error("Failed to generate AI explanation from prompt", e);
            return createGenericFallbackExplanation();
        }
    }

    @Override
    public boolean isAvailable() {
        try {
            // Simple health check - could be improved with actual API ping
            return aiProperties != null
                    && aiProperties.getApiKey() != null
                    && !aiProperties.getApiKey().isBlank();
        } catch (Exception e) {
            log.error("Error checking AI service availability", e);
            return false;
        }
    }

    @Override
    public AIServiceHealth getHealthStatus() {
        long avgResponseTime = totalRequests.get() > 0
                ? totalResponseTime.get() / totalRequests.get()
                : 0;

        return new AIServiceHealth(
                isAvailable(),
                "OpenAI",
                aiProperties.getModel(),
                avgResponseTime,
                requestsInLastMinute.get()
        );
    }

    private AIExplanation generateExplanationInternal(String prompt) {
        long startTime = System.currentTimeMillis();

        try {
            String rawResponse = callOpenAI(prompt);
            String[] parts = parseResponse(rawResponse);

            AIExplanation explanation = AIExplanation.builder()
                    .cause(parts[0])
                    .explanation(parts[1])
                    .suggestedAction(parts[2])
                    .confidence(calculateConfidence(rawResponse))
                    .rawResponse(rawResponse)
                    .generatedAt(LocalDateTime.now())
                    .build();

            // Update metrics
            long responseTime = System.currentTimeMillis() - startTime;
            totalResponseTime.addAndGet(responseTime);
            totalRequests.incrementAndGet();
            requestsInLastMinute.incrementAndGet();

            return explanation;
        } catch (Exception e) {
            log.error("Error generating explanation", e);
            throw e;
        }
    }

    private String buildPromptFromException(ReconciliationException exception) {
        return String.format("""
                Analyze this financial reconciliation exception:
                
                Type: %s
                Severity: %s
                Description: %s
                Financial Impact: %s %s
                
                Provide a structured response with:
                1. Root Cause: (One sentence explaining what caused this)
                2. Detailed Explanation: (2-3 sentences with context)
                3. Suggested Action: (Specific steps to resolve this)
                
                Keep the response concise and actionable.
                """,
                exception.getType(),
                exception.getSeverity(),
                exception.getDescription(),
                exception.getFinancialImpact().getCurrency(),
                exception.getFinancialImpact().getAmount()
        );
    }

    @SuppressWarnings("unchecked")
    @CircuitBreaker(name = "aiService", fallbackMethod = "callOpenAIFallback")
    private String callOpenAI(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(aiProperties.getApiKey());

        Map<String, Object> requestBody = Map.of(
                "model", aiProperties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", "You are a financial reconciliation expert. Provide clear, structured analysis."),
                        Map.of("role", "user", "content", prompt)
                ),
                "temperature", 0.7,
                "max_tokens", 500
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
        ResponseEntity<Map<String, Object>> response = restTemplate.postForEntity(
                OPENAI_API_URL,
                request,
                (Class<Map<String, Object>>)(Class<?>)Map.class
        );

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                return (String) message.get("content");
            }
        }

        throw new RuntimeException("Failed to get AI response");
    }

    /**
     * Fallback method for circuit breaker
     */
    private String callOpenAIFallback(String prompt, Exception e) {
        log.warn("Circuit breaker activated for AI service: {}", e.getMessage());
        return "Service temporarily unavailable. AI explanation could not be generated.";
    }

    private String[] parseResponse(String response) {
        // Parse structured response into cause, explanation, and suggested action
        final String[] result = new String[]{"", "", ""}; // [cause, explanation, suggestedAction]

        String[] lines = response.split("\n");
        StringBuilder currentSection = new StringBuilder();
        int currentType = -1; // -1=none, 0=cause, 1=explanation, 2=action

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.startsWith("1.") || trimmed.toLowerCase().contains("root cause")) {
                // Save previous section
                if (!currentSection.isEmpty() && currentType >= 0) {
                    result[currentType] = currentSection.toString().trim();
                }
                currentType = 0; // cause
                currentSection = new StringBuilder();
                currentSection.append(trimmed.replaceFirst("^1\\.\\s*", "")
                        .replaceFirst("(?i)root cause:\\s*", ""));
            } else if (trimmed.startsWith("2.") || trimmed.toLowerCase().contains("explanation")) {
                // Save previous section
                if (!currentSection.isEmpty() && currentType >= 0) {
                    result[currentType] = currentSection.toString().trim();
                }
                currentType = 1; // explanation
                currentSection = new StringBuilder();
                currentSection.append(trimmed.replaceFirst("^2\\.\\s*", "")
                        .replaceFirst("(?i)detailed explanation:\\s*", ""));
            } else if (trimmed.startsWith("3.") || trimmed.toLowerCase().contains("suggested action")) {
                // Save previous section
                if (!currentSection.isEmpty() && currentType >= 0) {
                    result[currentType] = currentSection.toString().trim();
                }
                currentType = 2; // action
                currentSection = new StringBuilder();
                currentSection.append(trimmed.replaceFirst("^3\\.\\s*", "")
                        .replaceFirst("(?i)suggested action:\\s*", ""));
            } else if (!trimmed.isEmpty() && currentType >= 0) {
                if (!currentSection.isEmpty()) {
                    currentSection.append(" ");
                }
                currentSection.append(trimmed);
            }
        }

        // Save last section
        if (!currentSection.isEmpty() && currentType >= 0) {
            result[currentType] = currentSection.toString().trim();
        }

        // Fallback: if parsing fails, use the whole response as explanation
        if (result[0].isEmpty() && result[1].isEmpty() && result[2].isEmpty()) {
            result[1] = response; // explanation
            result[0] = "Analysis provided below"; // cause
            result[2] = "Review the detailed explanation and take appropriate action"; // suggestedAction
        }

        return result;
    }

    private Double calculateConfidence(String response) {
        // Simple confidence calculation based on response quality
        double confidence = 0.5;

        if (response != null && !response.isEmpty()) {
            // Longer, more detailed responses are more confident
            if (response.length() > 200) {
                confidence += 0.2;
            }

            // Contains structured sections
            if (response.contains("1.") || response.contains("2.") || response.contains("3.")) {
                confidence += 0.15;
            }

            // Contains financial keywords
            if (response.toLowerCase().matches(".*(transaction|payment|amount|balance|reconciliation).*")) {
                confidence += 0.15;
            }
        }

        return Math.min(confidence, 1.0);
    }

    private AIExplanation createFallbackExplanation(ReconciliationException exception) {
        String fallbackExplanation = String.format(
                "A %s exception was detected with %s severity. " +
                        "The system was unable to generate an AI-powered explanation at this time. " +
                        "Manual review is recommended.",
                exception.getType(),
                exception.getSeverity()
        );

        return AIExplanation.builder()
                .cause("AI service unavailable")
                .explanation(fallbackExplanation)
                .suggestedAction("Review transaction details manually and consult with the finance team")
                .confidence(0.3)
                .rawResponse("Fallback response - AI service unavailable")
                .generatedAt(LocalDateTime.now())
                .build();
    }

    private AIExplanation createGenericFallbackExplanation() {
        return AIExplanation.builder()
                .cause("AI service unavailable")
                .explanation("The AI service is currently unavailable. Please try again later.")
                .suggestedAction("Retry the operation or contact support if the issue persists")
                .confidence(0.2)
                .rawResponse("Generic fallback response")
                .generatedAt(LocalDateTime.now())
                .build();
    }
}