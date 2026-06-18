package com.reconiq.matching.strategy;

import com.reconiq.matching.model.TransactionLike;
import com.reconiq.domain.valueobject.MatchingConfiguration;

/**
 * Strategy interface for different matching algorithms
 * Each strategy evaluates if two transactions match and calculates a score
 */
public interface MatchingStrategy {

    /**
     * Evaluate if two transactions match according to this strategy
     *
     * @param source Source transaction
     * @param target Target transaction
     * @param config Matching configuration
     * @return Strategy result with match status and score
     */
    StrategyResult evaluate(TransactionLike source, TransactionLike target, MatchingConfiguration config);

    /**
     * Get the name of this strategy
     */
    String getStrategyName();

    /**
     * Result of a strategy evaluation
     */
    record StrategyResult(
        boolean matches,
        double score,
        String reason,
        Object details
    ) {
        public static StrategyResult match(double score, String reason) {
            return new StrategyResult(true, score, reason, null);
        }

        public static StrategyResult match(double score, String reason, Object details) {
            return new StrategyResult(true, score, reason, details);
        }

        public static StrategyResult noMatch(String reason) {
            return new StrategyResult(false, 0.0, reason, null);
        }

        public static StrategyResult noMatch(String reason, Object details) {
            return new StrategyResult(false, 0.0, reason, details);
        }
    }
}



