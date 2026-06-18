package com.reconiq.domain.service;

import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;

import java.util.Optional;

/**
 * Strategy interface for transaction matching
 * Allows different matching algorithms to be plugged in
 */
public interface MatchingStrategy {

    /**
     * Attempts to find a match for the source transaction
     * @param source Source transaction to match
     * @param target Target transaction to compare against
     * @return MatchResult if match found, empty otherwise
     */
    Optional<MatchResult> match(TransactionRecord source, TransactionRecord target);

    /**
     * @return Priority of this strategy (lower = higher priority)
     */
    int getPriority();

    /**
     * @return Name of the strategy for logging
     */
    String getStrategyName();
}