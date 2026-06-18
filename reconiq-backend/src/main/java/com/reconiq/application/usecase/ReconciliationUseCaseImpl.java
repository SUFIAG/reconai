package com.reconiq.application.usecase;

import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.service.MatchingEngine;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.input.ReconciliationUseCase;
import com.reconiq.ports.output.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * PHASE 4: Reconciliation Use Case Implementation
 * Stage 3 of Reconciliation Pipeline
 *
 * FEATURES:
 * - Priority-based matching strategies
 * - Batch processing for performance
 * - Progress tracking
 * - Domain event publishing
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReconciliationUseCaseImpl implements ReconciliationUseCase {

    private final ReconciliationJobRepositoryPort jobRepository;
    private final TransactionRepositoryPort transactionRepository;
    private final MatchingEngine matchingEngine;
    private final DomainEventPublisherPort eventPublisher;
    private final AuditLogPort auditLogPort;

    @Override
    @Transactional
    public ReconciliationResult executeReconciliation(ReconciliationJobId jobId) {
        log.info("Stage 3 - Reconciliation Matching: Starting for job {}", jobId.getValue());
        long startTime = System.currentTimeMillis();

        // Load job
        ReconciliationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId.getValue()));

        if (job.getStatus() != ReconciliationJobStatus.PROCESSING) {
            throw new IllegalStateException("Job is not in PROCESSING state: " + job.getStatus());
        }

        // Counters for matching breakdown
        AtomicInteger exactMatches = new AtomicInteger(0);
        AtomicInteger feeMatches = new AtomicInteger(0);
        AtomicInteger dateToleranceMatches = new AtomicInteger(0);
        AtomicInteger fuzzyMatches = new AtomicInteger(0);
        AtomicInteger unmatchedCount = new AtomicInteger(0);

        // Stream unmatched transactions for memory efficiency
        try (var transactionStream = transactionRepository.streamByStatus(TransactionStatus.PENDING)) {

            transactionStream.forEach(transaction -> {
                try {
                    var matchResult = matchingEngine.findMatch(transaction);

                    if (matchResult.isPresent()) {
                        var result = matchResult.get();
                        transaction.markAsMatched(result, "SYSTEM");
                        transactionRepository.save(transaction);

                        // Track by match type
                        switch (result.getMatchType()) {
                            case EXACT -> exactMatches.incrementAndGet();
                            case FEE_TOLERANCE -> feeMatches.incrementAndGet();
                            case DATE_TOLERANCE -> dateToleranceMatches.incrementAndGet();
                            case FUZZY -> fuzzyMatches.incrementAndGet();
                        }

                        // Publish events
                        transaction.getDomainEvents().forEach(eventPublisher::publish);
                        transaction.clearDomainEvents();

                    } else {
                        transaction.markAsUnmatched();
                        transactionRepository.save(transaction);
                        unmatchedCount.incrementAndGet();
                    }

                } catch (Exception e) {
                    log.error("Failed to match transaction: {}", transaction.getId().getValue(), e);
                    transaction.markAsException();
                    transactionRepository.save(transaction);
                }
            });
        }

        // Calculate totals
        int totalMatched = exactMatches.get() + feeMatches.get() +
                dateToleranceMatches.get() + fuzzyMatches.get();
        int totalTransactions = totalMatched + unmatchedCount.get();

        // Update job
        job.updateProgress(totalMatched, unmatchedCount.get(), 0);
        job.complete();
        jobRepository.save(job);

        long durationMs = System.currentTimeMillis() - startTime;
        double matchRate = totalTransactions > 0 ? (totalMatched * 100.0 / totalTransactions) : 0.0;

        log.info("Reconciliation completed: {} matched, {} unmatched, {}ms",
                totalMatched, unmatchedCount.get(), durationMs);

        // Audit log
        auditLogPort.log(new AuditLogPort.AuditEntry(
                java.util.UUID.randomUUID().toString(),
                "ReconciliationJob",
                jobId.getValue(),
                "RECONCILIATION_COMPLETED",
                "SYSTEM",
                null,
                java.util.Map.of("status", ReconciliationJobStatus.PROCESSING),
                java.util.Map.of(
                        "status", ReconciliationJobStatus.COMPLETED,
                        "matchedCount", totalMatched,
                        "unmatchedCount", unmatchedCount.get(),
                        "matchRate", matchRate
                ),
                java.util.Map.of("durationMs", durationMs),
                LocalDateTime.now()
        ));

        return new ReconciliationResult(
                jobId.getValue(),
                totalTransactions,
                totalMatched,
                unmatchedCount.get(),
                matchRate,
                durationMs,
                new MatchingBreakdown(
                        exactMatches.get(),
                        feeMatches.get(),
                        dateToleranceMatches.get(),
                        fuzzyMatches.get()
                )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationJobResult getJobStatus(ReconciliationJobId jobId) {
        ReconciliationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId.getValue()));

        return new ReconciliationJobResult(
                job.getId().getValue(),
                job.getStatus().name(),
                job.getFileName(),
                job.getUploadedBy(),
                job.getTotalRecords(),
                job.getMatchedRecords(),
                job.getUnmatchedRecords(),
                job.getExceptionsCount(),
                job.getMatchRate(),
                job.getExceptionRate(),
                job.getProgressPercentage(),
                job.getStartedAt().format(DateTimeFormatter.ISO_DATE_TIME),
                job.getCompletedAt() != null ?
                        job.getCompletedAt().format(DateTimeFormatter.ISO_DATE_TIME) : null,
                job.getErrorMessage()
        );
    }
}