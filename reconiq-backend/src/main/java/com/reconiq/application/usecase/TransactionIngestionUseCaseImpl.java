package com.reconiq.application.usecase;

import com.reconiq.application.dto.TransactionImportDTO;
import com.reconiq.application.exception.CsvParseException;
import com.reconiq.application.mapper.TransactionMapper;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.input.TransactionIngestionUseCase;
import com.reconiq.ports.output.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * PHASE 4: Transaction Ingestion Use Case
 * Stage 2 of Reconciliation Pipeline
 *
 * FEATURES:
 * - Batch processing for memory efficiency
 * - Idempotency checks for duplicate prevention
 * - Domain event publishing
 * - Audit trail
 * - Error recovery
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionIngestionUseCaseImpl implements TransactionIngestionUseCase {

    private final TransactionRepositoryPort transactionRepository;
    private final ReconciliationJobRepositoryPort jobRepository;
    private final FileStoragePort fileStoragePort;
    private final CsvParserPort csvParserPort;
    private final DomainEventPublisherPort eventPublisher;
    private final AuditLogPort auditLogPort;
    private final TransactionMapper transactionMapper;

    @Value("${reconiq.reconciliation.batch.chunk-size:1000}")
    private int batchSize;

    @Override
    @Transactional
    public IngestionResult ingestTransactions(ReconciliationJobId jobId) {
        log.info("Stage 2 - Transaction Ingestion: Starting for job {}", jobId.getValue());

        // Load job
        ReconciliationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId.getValue()));

        if (job.getStatus() != ReconciliationJobStatus.PENDING) {
            throw new IllegalStateException("Job is not in PENDING state: " + job.getStatus());
        }

        // Load file
        byte[] fileContent = fileStoragePort.loadFile(job.getFileName());

        try (InputStream inputStream = new java.io.ByteArrayInputStream(fileContent);
             Stream<TransactionImportDTO> transactionStream = csvParserPort.streamTransactionsCsv(inputStream, job.getFileName())) {

            // Process in batches
            List<TransactionImportDTO> batch = new ArrayList<>();
            final int[] totalProcessed = {0};
            final int[] totalSkipped = {0};
            final List<String> errors = new ArrayList<>();

            transactionStream.forEach(dto -> {
                batch.add(dto);

                if (batch.size() >= batchSize) {
                    processBatch(batch, job, totalProcessed, totalSkipped, errors);
                    batch.clear();
                }
            });

            // Process remaining
            if (!batch.isEmpty()) {
                processBatch(batch, job, totalProcessed, totalSkipped, errors);
            }

            // Update job
            job.start(totalProcessed[0] + totalSkipped[0]);
            jobRepository.save(job);

            log.info("Transaction ingestion completed: {} processed, {} skipped",
                    totalProcessed[0], totalSkipped[0]);

            // Audit log
            auditLogPort.log(new AuditLogPort.AuditEntry(
                    java.util.UUID.randomUUID().toString(),
                    "ReconciliationJob",
                    jobId.getValue(),
                    "TRANSACTIONS_INGESTED",
                    "SYSTEM",
                    null,
                    java.util.Map.of("status", ReconciliationJobStatus.PENDING),
                    java.util.Map.of(
                            "status", ReconciliationJobStatus.PROCESSING,
                            "totalRecords", totalProcessed[0],
                            "skippedRecords", totalSkipped[0]
                    ),
                    java.util.Map.of("errors", errors),
                    LocalDateTime.now()
            ));

            return new IngestionResult(
                    jobId.getValue(),
                    totalProcessed[0],
                    totalSkipped[0],
                    errors
            );

        } catch (Exception e) {
            log.error("Transaction ingestion failed for job {}", jobId.getValue(), e);
            job.fail("Ingestion failed: " + e.getMessage());
            jobRepository.save(job);
            throw new CsvParseException("Failed to ingest transactions", e);
        }
    }

    private void processBatch(
            List<TransactionImportDTO> batch,
            ReconciliationJob job,
            int[] totalProcessed,
            int[] totalSkipped,
            List<String> errors
    ) {
        log.debug("Processing batch of {} transactions", batch.size());

        List<TransactionRecord> transactions = new ArrayList<>();

        for (TransactionImportDTO dto : batch) {
            try {
                // Check for duplicates
                if (transactionRepository.existsByExternalId(dto.externalId())) {
                    log.warn("Duplicate transaction skipped: {}", dto.externalId());
                    totalSkipped[0]++;
                    errors.add("Row " + dto.rowNumber() + ": Duplicate externalId - " + dto.externalId());
                    continue;
                }

                // Map to domain
                TransactionRecord transaction = transactionMapper.toDomain(dto, job.getUploadedBy());
                transactions.add(transaction);
                totalProcessed[0]++;

            } catch (Exception e) {
                log.error("Failed to process transaction at row {}", dto.rowNumber(), e);
                totalSkipped[0]++;
                errors.add("Row " + dto.rowNumber() + ": " + e.getMessage());
            }
        }

        // Bulk save
        if (!transactions.isEmpty()) {
            transactionRepository.saveAll(transactions);

            // Publish domain events
            transactions.forEach(tx -> {
                tx.getDomainEvents().forEach(eventPublisher::publish);
                tx.clearDomainEvents();
            });
        }
    }
}