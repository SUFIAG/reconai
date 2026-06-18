package com.reconiq.application.service.matching;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.enums.TransactionSource;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.TransactionId;
import com.reconiq.domain.valueobject.MatchingConfiguration;
import com.reconiq.matching.engine.TransactionMatchingEngine;
import com.reconiq.matching.model.TransactionLike;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Domain Matching Service
 * Bridges the matching engine with the domain model
 * Maintains clean architecture by adapting between layers
 */
@Service
@Slf4j
@Transactional
public class DomainMatchingService {

    private final TransactionMatchingEngine matchingEngine;
    private final TransactionRepositoryPort transactionRepository;

    public DomainMatchingService(TransactionMatchingEngine matchingEngine,
                                TransactionRepositoryPort transactionRepository) {
        this.matchingEngine = matchingEngine;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Find matches for unmatched transactions
     * @param sourceSystem Source system to match from
     * @param targetSystem Target system to match against (null for all others)
     * @return Map of source transaction IDs to their best matches
     */
    public Map<TransactionId, MatchResult> findMatches(TransactionSource sourceSystem,
                                                       TransactionSource targetSystem) {
        log.info("Finding matches: {} -> {}", sourceSystem,
            targetSystem != null ? targetSystem : "ALL");

        // Load unmatched transactions
        List<TransactionRecord> sourceTransactions = loadUnmatchedTransactions(sourceSystem);
        List<TransactionRecord> targetTransactions = loadUnmatchedTransactions(targetSystem, sourceSystem);

        log.info("Loaded {} source and {} target transactions",
            sourceTransactions.size(), targetTransactions.size());

        // Get matching configuration
        MatchingConfiguration config = getMatchingConfiguration();

        // Run matching engine
        Map<TransactionId, List<com.reconiq.domain.valueobject.MatchResult>> engineResults =
            runMatchingEngine(sourceTransactions, targetTransactions, config);

        // Convert to domain MatchResult
        Map<TransactionId, MatchResult> domainResults = new HashMap<>();
        for (Map.Entry<TransactionId, List<com.reconiq.domain.valueobject.MatchResult>> entry : engineResults.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                // Get best match (highest confidence)
                com.reconiq.domain.valueobject.MatchResult bestMatch = entry.getValue().get(0);
                domainResults.put(entry.getKey(), convertToDomainMatchResult(bestMatch, sourceTransactions));
            }
        }

        log.info("Found {} matches", domainResults.size());
        return domainResults;
    }

    /**
     * Apply matches to transactions
     * Updates transaction status and saves match results
     */
    public int applyMatches(Map<TransactionId, MatchResult> matches, String matchedBy) {
        int appliedCount = 0;

        for (Map.Entry<TransactionId, MatchResult> entry : matches.entrySet()) {
            TransactionId sourceId = entry.getKey();
            MatchResult matchResult = entry.getValue();

            try {
                // Load both transactions
                Optional<TransactionRecord> sourceOpt = transactionRepository.findById(sourceId);
                Optional<TransactionRecord> targetOpt = transactionRepository.findById(matchResult.getTargetTransactionId());

                if (sourceOpt.isEmpty() || targetOpt.isEmpty()) {
                    log.warn("Cannot apply match: transaction not found");
                    continue;
                }

                TransactionRecord source = sourceOpt.get();
                TransactionRecord target = targetOpt.get();

                // Apply match to both transactions
                source.markAsMatched(matchResult, matchedBy);
                target.markAsMatched(createReverseMatchResult(matchResult, sourceId), matchedBy);

                // Save both
                transactionRepository.save(source);
                transactionRepository.save(target);

                appliedCount++;

                log.debug("Applied match: {} <-> {} (confidence: {})",
                    sourceId.getValue(), matchResult.getTargetTransactionId().getValue(),
                    matchResult.getConfidenceScore());

            } catch (Exception e) {
                log.error("Error applying match for transaction {}: {}", sourceId.getValue(), e.getMessage());
            }
        }

        log.info("Applied {} matches successfully", appliedCount);
        return appliedCount;
    }

    /**
     * Mark unmatched transactions
     */
    public int markUnmatched(List<TransactionRecord> transactions) {
        int count = 0;
        for (TransactionRecord transaction : transactions) {
            if (transaction.canBeMatched()) {
                transaction.markAsUnmatched();
                transactionRepository.save(transaction);
                count++;
            }
        }
        return count;
    }

    // ============================================
    // PRIVATE HELPER METHODS
    // ============================================

    private List<TransactionRecord> loadUnmatchedTransactions(TransactionSource source) {
        if (source == null) {
            // Load all unmatched transactions
            return transactionRepository.findAllUnmatched();
        }

        // Load unmatched from specific source
        return transactionRepository.findUnmatchedBySource(source.name());
    }

    private List<TransactionRecord> loadUnmatchedTransactions(TransactionSource target, TransactionSource exclude) {
        List<TransactionRecord> unmatched = transactionRepository.findAllUnmatched();

        return unmatched.stream()
            .filter(t -> {
                // Exclude source system
                if (t.getSource() == exclude) {
                    return false;
                }
                // Filter by target if specified
                if (target != null && t.getSource() != target) {
                    return false;
                }
                return true;
            })
            .collect(Collectors.toList());
    }

    private MatchingConfiguration getMatchingConfiguration() {
        // Default fuzzy matching configuration
        // In production, this would come from job configuration or system settings
        return MatchingConfiguration.fuzzyMatch();
    }

    private Map<TransactionId, List<com.reconiq.domain.valueobject.MatchResult>> runMatchingEngine(
            List<TransactionRecord> sourceTransactions,
            List<TransactionRecord> targetTransactions,
            MatchingConfiguration config) {

        Map<TransactionId, List<com.reconiq.domain.valueobject.MatchResult>> results = new HashMap<>();

        for (TransactionRecord source : sourceTransactions) {
            // Create simple transaction adapter for matching engine
            SimpleTransaction sourceAdapter = new SimpleTransaction(source);

            List<TransactionLike> candidateAdapters = targetTransactions.stream()
                .filter(t -> !t.getSource().equals(source.getSource())) // Different source systems
                .map(SimpleTransaction::new)
                .map(st -> (TransactionLike) st)  // Explicit cast to interface type
                .collect(Collectors.toList());

            // Run matching engine (this uses the strategies we created)
            List<com.reconiq.domain.valueobject.MatchResult> matches =
                matchingEngine.findMatches(sourceAdapter, candidateAdapters, config);

            if (!matches.isEmpty()) {
                results.put(source.getId(), matches);
            }
        }

        return results;
    }

    private MatchResult convertToDomainMatchResult(com.reconiq.domain.valueobject.MatchResult engineResult,
                                                   List<TransactionRecord> sourceTransactions) {
        // Find source transaction to calculate amount difference
        TransactionRecord source = sourceTransactions.stream()
            .filter(t -> t.getId().getValue().equals(engineResult.getSourceTransactionId().toString()))
            .findFirst()
            .orElse(null);

        // Determine match type
        MatchType matchType = determineMatchType(engineResult);

        // Calculate amount difference if source found
        Money amountDiff = null;
        if (source != null && engineResult.getDetails() != null) {
            // Extract amount difference from details if available
            BigDecimal diff = BigDecimal.ZERO; // Default
            amountDiff = Money.of(diff, source.getAmount().getCurrency());
        }

        return MatchResult.builder()
            .sourceTransactionId(TransactionId.of(engineResult.getSourceTransactionId().toString()))
            .targetTransactionId(TransactionId.of(engineResult.getTargetTransactionId().toString()))
            .matchType(matchType)
            .confidenceScore(engineResult.getConfidence() / 100.0) // Convert from 0-100 to 0-1
            .amountDifference(amountDiff)
            .dateDifferenceInDays(extractDateDifference(engineResult))
            .matchReason(engineResult.getDetails() != null ?
                engineResult.getDetails().getNotes() : "Matched by engine")
            .matchedAt(LocalDateTime.now())
            .build();
    }

    private MatchResult createReverseMatchResult(MatchResult original, TransactionId sourceId) {
        return MatchResult.builder()
            .sourceTransactionId(original.getTargetTransactionId())
            .targetTransactionId(sourceId)
            .matchType(original.getMatchType())
            .confidenceScore(original.getConfidenceScore())
            .amountDifference(original.getAmountDifference())
            .dateDifferenceInDays(original.getDateDifferenceInDays())
            .matchReason(original.getMatchReason())
            .matchedAt(original.getMatchedAt())
            .build();
    }

    private MatchType determineMatchType(com.reconiq.domain.valueobject.MatchResult engineResult) {
        String type = engineResult.getMatchType();
        if (type == null) {
            return MatchType.FUZZY;
        }

        return switch (type) {
            case "EXACT_MATCH" -> MatchType.EXACT;
            case "AMOUNT_DATE_MATCH" -> MatchType.EXACT;
            case "AMOUNT_REFERENCE_MATCH" -> MatchType.FUZZY;
            default -> MatchType.FUZZY;
        };
    }

    private Integer extractDateDifference(com.reconiq.domain.valueobject.MatchResult engineResult) {
        if (engineResult.getDetails() != null && engineResult.getDetails().getDaysDifference() != null) {
            return engineResult.getDetails().getDaysDifference().intValue();
        }
        return 0;
    }

    /**
     * Simple adapter class to make TransactionRecord work with matching engine
     * This is a temporary bridge until we fully integrate the types
     */
    private static class SimpleTransaction implements TransactionLike {
        private final TransactionRecord record;

        public SimpleTransaction(TransactionRecord record) {
            this.record = record;
        }

        @Override
        public String getId() {
            return record.getId().getValue();
        }

        @Override
        public String getSourceSystem() {
            return record.getSource().name();
        }

        @Override
        public BigDecimal getAmount() {
            return record.getAmount().getAmount();
        }

        @Override
        public String getCurrency() {
            return record.getAmount().getCurrency().getCurrencyCode();
        }

        @Override
        public java.time.LocalDate getTransactionDate() {
            return record.getTransactionDate();
        }

        @Override
        public String getReference() {
            return record.getReferenceNumber();
        }

        @Override
        public String getDescription() {
            return record.getDescription();
        }

        @Override
        public Long getOrganizationId() {
            // This would come from a tenant context in real implementation
            return 1L; // Default for now
        }

        @Override
        public Long getMatchedTransactionId() {
            return record.isMatched() && record.getMatchResult() != null ?
                Long.parseLong(record.getMatchResult().getTargetTransactionId().getValue()) : null;
        }
    }
}







