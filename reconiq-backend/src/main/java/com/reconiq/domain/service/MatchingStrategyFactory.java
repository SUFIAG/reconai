package com.reconiq.domain.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Factory for managing matching strategies
 * Automatically discovers all strategy implementations via Spring DI
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchingStrategyFactory {

    private final List<MatchingStrategy> strategies;

    /**
     * Get all strategies ordered by priority
     */
    public List<MatchingStrategy> getAllStrategies() {
        List<MatchingStrategy> sorted = strategies.stream()
                .sorted(Comparator.comparingInt(MatchingStrategy::getPriority))
                .toList();

        log.debug("Loaded {} matching strategies: {}",
                sorted.size(),
                sorted.stream().map(MatchingStrategy::getStrategyName).toList());

        return sorted;
    }

    /**
     * Get strategy by name
     */
    public MatchingStrategy getStrategy(String strategyName) {
        return strategies.stream()
                .filter(s -> s.getStrategyName().equals(strategyName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown strategy: " + strategyName));
    }
}