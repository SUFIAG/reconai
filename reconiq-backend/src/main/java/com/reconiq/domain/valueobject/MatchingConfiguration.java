package com.reconiq.domain.valueobject;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Configuration for matching rules
 * Holds thresholds and weights for different matching strategies
 */
@Data
@Builder
public class MatchingConfiguration {
    
    // Minimum confidence score to consider a match (0-100)
    @Builder.Default
    private Double minimumConfidence = 70.0;
    
    // Amount matching
    @Builder.Default
    private BigDecimal amountTolerance = BigDecimal.ZERO;
    
    @Builder.Default
    private Double amountTolerancePercentage = 0.0;
    
    @Builder.Default
    private Double amountWeight = 0.4; // 40%
    
    // Date matching
    @Builder.Default
    private Integer dateTolerance = 0; // days
    
    @Builder.Default
    private Double dateWeight = 0.3; // 30%
    
    // Reference matching
    @Builder.Default
    private Double referenceSimilarityThreshold = 0.8;
    
    @Builder.Default
    private Double referenceWeight = 0.2; // 20%
    
    // Description matching
    @Builder.Default
    private Double descriptionSimilarityThreshold = 0.7;
    
    @Builder.Default
    private Double descriptionWeight = 0.1; // 10%
    
    // Matching behavior
    @Builder.Default
    private boolean allowOneToMany = false;
    
    @Builder.Default
    private boolean allowManyToOne = false;
    
    @Builder.Default
    private boolean requireSameCounterparty = false;
    
    @Builder.Default
    private boolean requireOppositeSigns = false; // DR/CR matching
    
    /**
     * Validate that weights sum to 1.0
     */
    public boolean validateWeights() {
        double sum = amountWeight + dateWeight + referenceWeight + descriptionWeight;
        return Math.abs(sum - 1.0) < 0.001;
    }
    
    /**
     * Get default configuration for exact matching
     */
    public static MatchingConfiguration exactMatch() {
        return MatchingConfiguration.builder()
            .minimumConfidence(100.0)
            .amountTolerance(BigDecimal.ZERO)
            .dateTolerance(0)
            .referenceSimilarityThreshold(1.0)
            .build();
    }
    
    /**
     * Get default configuration for fuzzy matching
     */
    public static MatchingConfiguration fuzzyMatch() {
        return MatchingConfiguration.builder()
            .minimumConfidence(75.0)
            .amountTolerancePercentage(1.0) // 1% tolerance
            .dateTolerance(2) // 2 days
            .referenceSimilarityThreshold(0.8)
            .build();
    }
    
    /**
     * Get default configuration for relaxed matching
     */
    public static MatchingConfiguration relaxedMatch() {
        return MatchingConfiguration.builder()
            .minimumConfidence(60.0)
            .amountTolerancePercentage(5.0) // 5% tolerance
            .dateTolerance(7) // 1 week
            .referenceSimilarityThreshold(0.7)
            .allowOneToMany(true)
            .build();
    }
}
