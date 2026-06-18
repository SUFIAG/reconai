package com.reconiq.matching.strategy;

import com.reconiq.matching.model.TransactionLike;
import com.reconiq.domain.valueobject.MatchingConfiguration;
import org.springframework.stereotype.Component;

/**
 * Strategy for matching transactions based on reference number
 * Uses Levenshtein distance for fuzzy string matching
 */
@Component
public class ReferenceMatchingStrategy implements MatchingStrategy {

    @Override
    public StrategyResult evaluate(TransactionLike source, TransactionLike target, MatchingConfiguration config) {
        String sourceRef = normalizeString(source.getReference());
        String targetRef = normalizeString(target.getReference());

        // If either reference is null or empty, skip this strategy
        if (sourceRef == null || targetRef == null) {
            return StrategyResult.match(0.5, "Reference not available",
                new ReferenceDetails(source.getReference(), target.getReference(), 0.0));
        }

        // Check if exact match
        if (sourceRef.equals(targetRef)) {
            return StrategyResult.match(1.0, "Exact reference match",
                new ReferenceDetails(source.getReference(), target.getReference(), 1.0));
        }

        // Calculate similarity using Levenshtein distance
        double similarity = calculateSimilarity(sourceRef, targetRef);

        // Check threshold
        Double threshold = config.getReferenceSimilarityThreshold();
        if (threshold != null && similarity >= threshold) {
            return StrategyResult.match(similarity,
                String.format("Reference similarity %.2f%% meets threshold of %.2f%%",
                    similarity * 100, threshold * 100),
                new ReferenceDetails(source.getReference(), target.getReference(), similarity));
        }

        // No match
        return StrategyResult.noMatch(
            String.format("Reference similarity %.2f%% below threshold of %.2f%%",
                similarity * 100, threshold != null ? threshold * 100 : 80.0),
            new ReferenceDetails(source.getReference(), target.getReference(), similarity));
    }

    /**
     * Normalize string for comparison
     */
    private String normalizeString(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        return str.trim().toUpperCase().replaceAll("\\s+", " ");
    }

    /**
     * Calculate string similarity using Levenshtein distance
     * Returns a value between 0.0 (completely different) and 1.0 (identical)
     */
    private double calculateSimilarity(String s1, String s2) {
        if (s1.equals(s2)) {
            return 1.0;
        }

        int distance = levenshteinDistance(s1, s2);
        int maxLength = Math.max(s1.length(), s2.length());

        if (maxLength == 0) {
            return 1.0;
        }

        return 1.0 - ((double) distance / maxLength);
    }

    /**
     * Calculate Levenshtein distance between two strings
     */
    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }

        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }

        return dp[s1.length()][s2.length()];
    }

    @Override
    public String getStrategyName() {
        return "REFERENCE_MATCHING";
    }

    record ReferenceDetails(
        String sourceReference,
        String targetReference,
        Double similarity
    ) {}
}



