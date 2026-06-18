package com.reconiq.matching.engine;

import com.reconiq.matching.model.TransactionLike;
import com.reconiq.domain.valueobject.MatchResult;
import com.reconiq.domain.valueobject.MatchingConfiguration;
import com.reconiq.matching.strategy.MatchingStrategy;
import com.reconiq.matching.strategy.AmountMatchingStrategy;
import com.reconiq.matching.strategy.DateMatchingStrategy;
import com.reconiq.matching.strategy.ReferenceMatchingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core matching engine for transaction reconciliation
 * Applies multiple strategies and calculates confidence scores
 */
@Service
@Slf4j
public class TransactionMatchingEngine {

    private final AmountMatchingStrategy amountStrategy;
    private final DateMatchingStrategy dateStrategy;
    private final ReferenceMatchingStrategy referenceStrategy;

    public TransactionMatchingEngine(AmountMatchingStrategy amountStrategy,
                                    DateMatchingStrategy dateStrategy,
                                    ReferenceMatchingStrategy referenceStrategy) {
        this.amountStrategy = amountStrategy;
        this.dateStrategy = dateStrategy;
        this.referenceStrategy = referenceStrategy;
    }

    /**
     * Find potential matches for a single transaction
     */
    public List<MatchResult> findMatches(TransactionLike source,
                                        List<TransactionLike> candidates,
                                        MatchingConfiguration config) {

        log.debug("Finding matches for transaction {} against {} candidates",
            source.getId(), candidates.size());

        List<MatchResult> matches = new ArrayList<>();

        for (TransactionLike candidate : candidates) {
            // Skip if same source system (can't match with itself)
            if (source.getSourceSystem().equals(candidate.getSourceSystem())) {
                continue;
            }

            // Skip if different organizations (multi-tenant safety check)
            // Handle null organizationId gracefully for backward compatibility
            if (source.getOrganizationId() != null && candidate.getOrganizationId() != null) {
                if (!source.getOrganizationId().equals(candidate.getOrganizationId())) {
                    continue;
                }
            } else {
                // TODO: SECURITY - Make organizationId mandatory once all adapters provide it
                log.warn("Transaction without organization ID encountered: {} or {}. Skipping for safety.",
                    source.getId(), candidate.getId());
                continue;
            }

            // Skip if already matched
            if (candidate.getMatchedTransactionId() != null) {
                continue;
            }

            // Evaluate match
            MatchResult matchResult = evaluateMatch(source, candidate, config);

            // Add if meets threshold
            if (matchResult != null && matchResult.meetsThreshold(config.getMinimumConfidence())) {
                matches.add(matchResult);
            }
        }

        log.debug("Found {} potential matches for transaction {}", matches.size(), source.getId());

        // Sort by confidence descending
        matches.sort((m1, m2) -> Double.compare(m2.getConfidence(), m1.getConfidence()));

        return matches;
    }

    /**
     * Find matches for a batch of transactions
     */
    public Map<Long, List<MatchResult>> findMatchesBatch(List<TransactionLike> sourceTransactions,
                                                         List<TransactionLike> targetTransactions,
                                                         MatchingConfiguration config) {

        log.info("Starting batch matching: {} source vs {} target transactions",
            sourceTransactions.size(), targetTransactions.size());

        Map<Long, List<MatchResult>> batchResults = new HashMap<>();

        // Group target transactions by source system for efficient lookup
        Map<String, List<TransactionLike>> targetsBySystem = targetTransactions.stream()
            .collect(Collectors.groupingBy(TransactionLike::getSourceSystem));

        for (TransactionLike source : sourceTransactions) {
            // Get candidates from different source systems
            List<TransactionLike> candidates = targetsBySystem.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(source.getSourceSystem()))
                .flatMap(entry -> entry.getValue().stream())
                .collect(Collectors.toList());

            List<MatchResult> matches = findMatches(source, candidates, config);
            if (!matches.isEmpty()) {
                // Parse ID - TransactionLike.getId() returns String
                try {
                    Long sourceIdLong = Long.parseLong(source.getId());
                    batchResults.put(sourceIdLong, matches);
                } catch (NumberFormatException e) {
                    log.warn("Cannot parse transaction ID as Long: {}", source.getId());
                }
            }
        }

        log.info("Batch matching complete: {} transactions matched", batchResults.size());

        return batchResults;
    }

    /**
     * Evaluate if two transactions match and calculate confidence score
     */
    private MatchResult evaluateMatch(TransactionLike source, TransactionLike target, MatchingConfiguration config) {
        // Apply all strategies
        MatchingStrategy.StrategyResult amountResult = amountStrategy.evaluate(source, target, config);
        MatchingStrategy.StrategyResult dateResult = dateStrategy.evaluate(source, target, config);
        MatchingStrategy.StrategyResult referenceResult = referenceStrategy.evaluate(source, target, config);

        // Check if all required strategies passed
        if (!amountResult.matches() || !dateResult.matches()) {
            // Amount and date are mandatory - if either fails, no match
            return null;
        }

        // Calculate weighted confidence score
        double confidence = calculateConfidence(amountResult, dateResult, referenceResult, config);

        // Parse IDs - TransactionLike returns String, but MatchResult needs Long
        Long sourceIdLong;
        Long targetIdLong;
        try {
            sourceIdLong = Long.parseLong(source.getId());
            targetIdLong = Long.parseLong(target.getId());
        } catch (NumberFormatException e) {
            log.warn("Cannot parse transaction IDs as Long: {} <-> {}", source.getId(), target.getId());
            return null;
        }

        // Build match result
        return MatchResult.builder()
            .sourceTransactionId(sourceIdLong)
            .targetTransactionId(targetIdLong)
            .confidence(confidence)
            .matchType(determineMatchType(amountResult, dateResult, referenceResult))
            .matchedBy("RULE_BASED_ENGINE")
            .rulesApplied(Arrays.asList(
                amountStrategy.getStrategyName(),
                dateStrategy.getStrategyName(),
                referenceStrategy.getStrategyName()
            ))
            .details(MatchResult.MatchDetails.builder()
                .amountMatch(amountResult.matches())
                .amountScore(amountResult.score())
                .dateMatch(dateResult.matches())
                .dateScore(dateResult.score())
                .referenceMatch(referenceResult.matches())
                .referenceScore(referenceResult.score())
                .notes(String.format("Amount: %s | Date: %s | Reference: %s",
                    amountResult.reason(), dateResult.reason(), referenceResult.reason()))
                .build())
            .matchedAt(LocalDateTime.now())
            .build();
    }

    /**
     * Calculate overall confidence score using weighted average
     */
    private double calculateConfidence(MatchingStrategy.StrategyResult amountResult,
                                      MatchingStrategy.StrategyResult dateResult,
                                      MatchingStrategy.StrategyResult referenceResult,
                                      MatchingConfiguration config) {

        double totalWeight = config.getAmountWeight() + config.getDateWeight() + config.getReferenceWeight();

        double weightedScore =
            (amountResult.score() * config.getAmountWeight()) +
            (dateResult.score() * config.getDateWeight()) +
            (referenceResult.score() * config.getReferenceWeight());

        double confidence = (weightedScore / totalWeight) * 100.0;

        // Round to 2 decimal places
        return Math.round(confidence * 100.0) / 100.0;
    }

    /**
     * Determine match type based on strategy results
     */
    private String determineMatchType(MatchingStrategy.StrategyResult amountResult,
                                    MatchingStrategy.StrategyResult dateResult,
                                    MatchingStrategy.StrategyResult referenceResult) {

        if (amountResult.score() == 1.0 && dateResult.score() == 1.0 && referenceResult.score() == 1.0) {
            return "EXACT_MATCH";
        } else if (amountResult.score() == 1.0 && dateResult.score() == 1.0) {
            return "AMOUNT_DATE_MATCH";
        } else if (amountResult.score() == 1.0 && referenceResult.score() >= 0.9) {
            return "AMOUNT_REFERENCE_MATCH";
        } else {
            return "FUZZY_MATCH";
        }
    }

    /**
     * Resolve conflicts when multiple matches exist for a single transaction
     * Returns the match with highest confidence
     */
    public MatchResult resolveConflicts(List<MatchResult> matches) {
        if (matches == null || matches.isEmpty()) {
            return null;
        }

        if (matches.size() == 1) {
            return matches.get(0);
        }

        // Return match with highest confidence
        return matches.stream()
            .max(Comparator.comparing(MatchResult::getConfidence))
            .orElse(null);
    }
}






