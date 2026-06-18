package com.reconiq.application.usecase;

import com.reconiq.application.exception.ReconciliationFailedException;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.service.ExceptionDetectionService;
import com.reconiq.domain.service.MatchingStrategy;
import com.reconiq.domain.service.MatchingStrategyFactory;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Main reconciliation orchestration service
 * Coordinates matching strategies and exception detection
 *
 * FIXED: Updated to use correct API methods
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationService {

    private final ReconciliationJobRepositoryPort jobRepository;
    private final TransactionRepositoryPort transactionRepository;
    private final ReconciliationExceptionRepositoryPort exceptionRepository;
    private final MatchingStrategyFactory strategyFactory;
    private final ExceptionDetectionService exceptionDetectionService;

    @Transactional
    public void executeReconciliation(ReconciliationJobId jobId) {
        log.info("Starting reconciliation for job: {}", jobId.getValue());

        try {
            // Load job
            ReconciliationJob job = jobRepository.findById(jobId)
                    .orElseThrow(() -> new ReconciliationFailedException("Job not found: " + jobId.getValue()));

            // Get unmatched transactions (FIXED: Added limit parameter)
            List<TransactionRecord> unmatchedTransactions = transactionRepository.findUnmatched(10000);

            if (unmatchedTransactions.isEmpty()) {
                log.info("No unmatched transactions found for job: {}", jobId.getValue());
                job.start(0);
                job.complete();
                jobRepository.save(job);
                return;
            }

            job.start(unmatchedTransactions.size());
            jobRepository.save(job);

            log.info("Processing {} unmatched transactions", unmatchedTransactions.size());

            // Perform matching
            MatchingResults results = performMatching(unmatchedTransactions);

            // Persist matched transactions
            transactionRepository.saveAll(results.matchedTransactions);

            // Detect exceptions
            List<ReconciliationException> exceptions = detectExceptions(
                    unmatchedTransactions,
                    results.matchedTransactions
            );

            // Persist exceptions
            exceptions.forEach(exceptionRepository::save);

            // Update job progress
            job.updateProgress(
                    results.matchedTransactions.size(),
                    results.unmatchedTransactions.size(),
                    exceptions.size()
            );
            job.complete();
            jobRepository.save(job);

            log.info("Reconciliation completed for job: {}. Matched: {}, Unmatched: {}, Exceptions: {}",
                    jobId.getValue(),
                    results.matchedTransactions.size(),
                    results.unmatchedTransactions.size(),
                    exceptions.size());

        } catch (Exception e) {
            log.error("Reconciliation failed for job: {}", jobId.getValue(), e);

            ReconciliationJob job = jobRepository.findById(jobId).orElse(null);
            if (job != null) {
                job.fail(e.getMessage());
                jobRepository.save(job);
            }

            throw new ReconciliationFailedException("Reconciliation failed: " + e.getMessage(), e);
        }
    }

    private MatchingResults performMatching(List<TransactionRecord> transactions) {
        log.debug("Performing matching on {} transactions", transactions.size());

        List<TransactionRecord> matched = new ArrayList<>();
        List<TransactionRecord> unmatched = new ArrayList<>();
        Set<String> processedIds = new HashSet<>();

        List<MatchingStrategy> strategies = strategyFactory.getAllStrategies();

        // Try to match each transaction
        for (TransactionRecord source : transactions) {
            if (processedIds.contains(source.getId().getValue())) {
                continue; // Already matched as target
            }

            boolean foundMatch = false;

            // Try each strategy in priority order
            for (MatchingStrategy strategy : strategies) {
                Optional<MatchResult> matchResult = tryMatchWithStrategy(
                        source,
                        transactions,
                        processedIds,
                        strategy
                );

                if (matchResult.isPresent()) {
                    MatchResult result = matchResult.get();

                    // FIXED: Mark both transactions as matched with matchedBy parameter
                    source.markAsMatched(result, "SYSTEM");
                    matched.add(source);

                    // Find and mark target
                    transactions.stream()
                            .filter(t -> t.getId().equals(result.getTargetTransactionId()))
                            .findFirst()
                            .ifPresent(target -> {
                                target.markAsMatched(result, "SYSTEM");
                                matched.add(target);
                                processedIds.add(target.getId().getValue());
                            });

                    processedIds.add(source.getId().getValue());
                    foundMatch = true;
                    break; // Stop trying other strategies
                }
            }

            if (!foundMatch && !processedIds.contains(source.getId().getValue())) {
                source.markAsUnmatched();
                unmatched.add(source);
                processedIds.add(source.getId().getValue());
            }
        }

        log.info("Matching completed. Matched: {}, Unmatched: {}",
                matched.size(), unmatched.size());

        return new MatchingResults(matched, unmatched);
    }

    private Optional<MatchResult> tryMatchWithStrategy(
            TransactionRecord source,
            List<TransactionRecord> allTransactions,
            Set<String> processedIds,
            MatchingStrategy strategy) {

        for (TransactionRecord target : allTransactions) {
            // Skip if already processed or same transaction
            if (processedIds.contains(target.getId().getValue()) ||
                    source.getId().equals(target.getId())) {
                continue;
            }

            Optional<MatchResult> matchResult = strategy.match(source, target);
            if (matchResult.isPresent()) {
                return matchResult;
            }
        }

        return Optional.empty();
    }

    private List<ReconciliationException> detectExceptions(
            List<TransactionRecord> allTransactions,
            List<TransactionRecord> matchedTransactions) {

        log.debug("Detecting exceptions...");

        List<ReconciliationException> exceptions = new ArrayList<>();

        // Detect missing settlements
        exceptions.addAll(exceptionDetectionService.detectMissingSettlements(
                allTransactions,
                matchedTransactions
        ));

        // Detect duplicates
        exceptions.addAll(exceptionDetectionService.detectDuplicates(allTransactions));

        // Mark transactions with exceptions
        exceptions.forEach(exception ->
                transactionRepository.findById(exception.getTransactionId())
                        .ifPresent(transaction -> {
                            transaction.markAsException();
                            transactionRepository.save(transaction);
                        })
        );

        return exceptions;
    }

    // DTO for matching results
    private record MatchingResults(
            List<TransactionRecord> matchedTransactions,
            List<TransactionRecord> unmatchedTransactions
    ) {}
}