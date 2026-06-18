package com.reconiq.domain.valueobject;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a match result between two transactions
 * Contains the matched transactions, confidence score, and matching metadata
 */
@Data
@Builder
public class MatchResult {
    
    private Long sourceTransactionId;
    private Long targetTransactionId;
    private Double confidence;
    private String matchType;
    private String matchedBy;
    private List<String> rulesApplied;
    private MatchDetails details;
    private LocalDateTime matchedAt;
    
    @Data
    @Builder
    public static class MatchDetails {
        private boolean amountMatch;
        private Double amountScore;
        private BigDecimal amountDifference;
        
        private boolean dateMatch;
        private Double dateScore;
        private Long daysDifference;
        
        private boolean referenceMatch;
        private Double referenceScore;
        private Double referenceSimilarity;
        
        private boolean descriptionMatch;
        private Double descriptionScore;
        private Double descriptionSimilarity;
        
        private String notes;
    }
    
    /**
     * Check if this match meets the minimum confidence threshold
     */
    public boolean meetsThreshold(double threshold) {
        return confidence >= threshold;
    }
    
    /**
     * Get match quality category
     */
    public MatchQuality getQuality() {
        if (confidence >= 95.0) return MatchQuality.EXCELLENT;
        if (confidence >= 85.0) return MatchQuality.HIGH;
        if (confidence >= 70.0) return MatchQuality.MEDIUM;
        if (confidence >= 50.0) return MatchQuality.LOW;
        return MatchQuality.POOR;
    }
    
    public enum MatchQuality {
        EXCELLENT, HIGH, MEDIUM, LOW, POOR
    }
}
