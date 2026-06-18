package com.reconiq.domain.service;

import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * PHASE 4/5: Matching Engine Domain Service
 * Orchestrates matching strategies with priority-based execution
 * <p>
 * PURE DOMAIN LOGIC - NO INFRASTRUCTURE DEPENDENCIES
 * Spring @Service removed - wired through application layer
 */
@Slf4j
@RequiredArgsConstructor
public class MatchingEngine {

    private final List<MatchingStrategy> strategies;
    private final TransactionRepositoryPort transactionRepository;

    /**
     * Find best match for a transaction using priority-based strategies
     *
     * @param source Transaction to match
     * @return Best match result if found
     */
    public Optional<MatchResult> findMatch(TransactionRecord source) {
        log.debug("Finding match for transaction: {}", source.getExternalId());

        // Only match against PENDING or UNMATCHED transactions
        List<TransactionRecord> candidates = transactionRepository.findUnmatched(1000);

        if (candidates.isEmpty()) {
            log.debug("No candidate transactions available for matching");
            return Optional.empty();
        }

        // Execute strategies in priority order
        return strategies.stream()
                .sorted(Comparator.comparingInt(MatchingStrategy::getPriority))
                .flatMap(strategy -> {
                    log.debug("Executing strategy: {} (priority: {})",
                            strategy.getStrategyName(), strategy.getPriority());

                    // Try to match against each candidate
                    for (TransactionRecord candidate : candidates) {
                        if (!candidate.canBeMatched()) {
                            continue;
                        }

                        Optional<MatchResult> result = strategy.match(source, candidate);
                        if (result.isPresent()) {
                            log.info("Match found using {}: {} <-> {}",
                                    strategy.getStrategyName(),
                                    source.getExternalId(),
                                    candidate.getExternalId());
                            return Optional.of(result.get()).stream();
                        }
                    }
                    return Optional.<MatchResult>empty().stream();
                })
                .findFirst();
    }

    /**
     * Find multiple potential matches (for manual review)
     * Returns top N matches sorted by confidence score
     */
    public List<MatchResult> findPotentialMatches(TransactionRecord source, int limit) {
        log.debug("Finding potential matches for transaction: {}", source.getExternalId());

        List<TransactionRecord> candidates = transactionRepository.findUnmatched(1000);

        return strategies.stream()
                .sorted(Comparator.comparingInt(MatchingStrategy::getPriority))
                .flatMap(strategy ->
                        candidates.stream()
                                .filter(TransactionRecord::canBeMatched)
                                .map(candidate -> strategy.match(source, candidate))
                                .filter(Optional::isPresent)
                                .map(Optional::get)
                )
                .sorted(Comparator.comparingDouble(MatchResult::getConfidenceScore).reversed())
                .limit(limit)
                .toList();
    }
}