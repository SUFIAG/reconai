package com.reconiq.application.service;

import com.reconiq.domain.enums.MatchType;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.MatchingConfiguration;
import com.reconiq.domain.valueobject.TransactionId;
import com.reconiq.matching.engine.TransactionMatchingEngine;
import com.reconiq.matching.model.TransactionLike;
import com.reconiq.matching.model.TransactionRecordAdapter;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Service for processing reconciliation jobs asynchronously
 * Integrates the matching engine with job execution
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ReconciliationJobProcessor {

    private final ReconciliationJobRepositoryPort jobRepository;
    private final TransactionRepositoryPort transactionRepository;
    private final TransactionMatchingEngine matchingEngine;

    /**
     * Process a reconciliation job asynchronously
     * Returns CompletableFuture for async tracking
     */
    @Async("reconiqTaskExecutor")
    @Transactional
    public CompletableFuture<Void> processJobAsync(ReconciliationJob job) {
        log.info("Starting async processing of job: {}", job.getId().getValue());

        try {
            processJob(job);
            return CompletableFuture.completedFuture(null);
        } catch (Exception e) {
            log.error("Error processing job {}: {}", job.getId().getValue(), e.getMessage(), e);
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Process a reconciliation job synchronously
     * Main reconciliation logic
     */
    @Transactional
    public void processJob(ReconciliationJob job) {
        log.info("Processing job {}: {}", job.getId().getValue(), job.getFileName());

        try {
            // Step 1: Load ALL unmatched transactions (simple approach for MVP)
            log.debug("Loading unmatched transactions for matching");
            List<TransactionRecord> allUnmatched = transactionRepository.findAllUnmatched();

            log.info("Loaded {} unmatched transactions", allUnmatched.size());

            if (allUnmatched.size() < 2) {
                log.warn("Not enough transactions to match - completing job");
                job.start(allUnmatched.size());
                job.complete();
                jobRepository.save(job);
                return;
            }

            // Step 2: Start job
            job.start(allUnmatched.size());
            jobRepository.save(job);

            // Step 3: Split into arbitrary groups for cross-matching
            // TODO: Replace with proper source/target system filtering
            List<TransactionRecord> sourceGroup = allUnmatched.subList(0, Math.min(allUnmatched.size() / 2, allUnmatched.size()));
            List<TransactionRecord> targetGroup = allUnmatched.subList(Math.min(allUnmatched.size() / 2, allUnmatched.size()), allUnmatched.size());

            // Step 4: Convert to TransactionLike for matching engine
            List<TransactionLike> sourceLike = sourceGroup.stream()
                .map(TransactionRecordAdapter::wrap)
                .collect(Collectors.toList());

            List<TransactionLike> targetLike = targetGroup.stream()
                .map(TransactionRecordAdapter::wrap)
                .collect(Collectors.toList());

            // Step 5: Run matching engine
            log.debug("Running matching engine");
            MatchingConfiguration config = MatchingConfiguration.fuzzyMatch();
            Map<Long, List<com.reconiq.domain.valueobject.MatchResult>> matchResults =
                matchingEngine.findMatchesBatch(sourceLike, targetLike, config);

            log.info("Matching complete - found {} potential matches", matchResults.size());

            // Step 6: Save match results
            int matchedCount = saveMatchResults(matchResults);

            // Step 7: Update job with results
            int unmatchedCount = allUnmatched.size() - (matchedCount * 2);
            job.updateProgress(matchedCount * 2, unmatchedCount, 0);
            job.complete();
            jobRepository.save(job);

            log.info("Job {} completed successfully. Matched: {}, Unmatched: {}",
                job.getId().getValue(), matchedCount, unmatchedCount);

        } catch (Exception e) {
            log.error("Job {} failed: {}", job.getId().getValue(), e.getMessage(), e);
            job.fail(e.getMessage());
            jobRepository.save(job);
            throw e;
        }
    }

    /**
     * Save match results to database
     */
    private int saveMatchResults(Map<Long, List<com.reconiq.domain.valueobject.MatchResult>> matchResults) {
        int matchedCount = 0;

        for (Map.Entry<Long, List<com.reconiq.domain.valueobject.MatchResult>> entry : matchResults.entrySet()) {
            Long sourceId = entry.getKey();
            List<com.reconiq.domain.valueobject.MatchResult> matches = entry.getValue();

            if (matches.isEmpty()) {
                continue;
            }

            // Resolve conflicts and get best match
            com.reconiq.domain.valueobject.MatchResult bestMatch = matchingEngine.resolveConflicts(matches);
            if (bestMatch == null) {
                continue;
            }

            // Save match if confidence meets threshold
            try {
                saveMatch(TransactionId.of(String.valueOf(sourceId)), bestMatch);
                matchedCount++;
            } catch (Exception e) {
                log.error("Failed to save match for transaction {}: {}", sourceId, e.getMessage());
            }
        }

        return matchedCount;
    }

    /**
     * Save a match between two transactions
     * Updates BOTH source and target transactions
     */
    private void saveMatch(TransactionId sourceId, com.reconiq.domain.valueobject.MatchResult matchResult) {
        // Load source transaction
        Optional<TransactionRecord> sourceOpt = transactionRepository.findById(sourceId);
        if (sourceOpt.isEmpty()) {
            log.warn("Source transaction not found: {}", sourceId.getValue());
            return;
        }

        // Load target transaction
        TransactionId targetId = TransactionId.of(String.valueOf(matchResult.getTargetTransactionId()));
        Optional<TransactionRecord> targetOpt = transactionRepository.findById(targetId);
        if (targetOpt.isEmpty()) {
            log.warn("Target transaction not found: {}", targetId.getValue());
            return;
        }

        TransactionRecord source = sourceOpt.get();
        TransactionRecord target = targetOpt.get();

        // Convert matching engine result to domain model MatchResult
        com.reconiq.domain.model.reconciliation.MatchResult domainMatchResult =
            convertToDomainMatchResult(matchResult);

        // Create reverse match result for target transaction
        com.reconiq.domain.model.reconciliation.MatchResult reverseMatchResult =
            com.reconiq.domain.model.reconciliation.MatchResult.builder()
                .sourceTransactionId(targetId)  // Reverse: target becomes source
                .targetTransactionId(sourceId)  // Reverse: source becomes target
                .matchType(domainMatchResult.getMatchType())
                .confidenceScore(domainMatchResult.getConfidenceScore())
                .matchReason(domainMatchResult.getMatchReason())
                .matchedAt(domainMatchResult.getMatchedAt())
                .build();

        // Mark BOTH transactions as matched
        source.markAsMatched(domainMatchResult, "MATCHING_ENGINE");
        target.markAsMatched(reverseMatchResult, "MATCHING_ENGINE");

        // Save both transactions
        transactionRepository.save(source);
        transactionRepository.save(target);

        log.debug("Saved bidirectional match: {} <-> {} (confidence: {}%)",
            sourceId.getValue(), matchResult.getTargetTransactionId(), matchResult.getConfidence());
    }

    /**
     * Convert matching engine MatchResult to domain model MatchResult
     */
    private com.reconiq.domain.model.reconciliation.MatchResult convertToDomainMatchResult(
            com.reconiq.domain.valueobject.MatchResult engineResult) {

        // Parse match type from string to enum
        MatchType matchType;
        try {
            matchType = MatchType.valueOf(engineResult.getMatchType());
        } catch (Exception e) {
            matchType = MatchType.FUZZY;  // Default fallback
        }

        // Build domain match result
            return com.reconiq.domain.model.reconciliation.MatchResult.builder()
            .sourceTransactionId(TransactionId.of(String.valueOf(engineResult.getSourceTransactionId())))
            .targetTransactionId(TransactionId.of(String.valueOf(engineResult.getTargetTransactionId())))
            .matchType(matchType)
            .confidenceScore(engineResult.getConfidence() / 100.0)  // Convert percentage to 0.0-1.0
            .matchReason(engineResult.getDetails() != null ? engineResult.getDetails().getNotes() : "Matched by engine")
            .matchedAt(engineResult.getMatchedAt())
            .build();
    }
}








