package com.reconiq.application.usecase;

import com.reconiq.application.dto.TransactionImportDTO;
import com.reconiq.application.exception.CsvParseException;
import com.reconiq.application.exception.FileProcessingException;
import com.reconiq.domain.enums.TransactionSource;
import com.reconiq.domain.enums.TransactionType;
import com.reconiq.domain.exception.ReconciliationJobNotFoundException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.output.CsvParserPort;
import com.reconiq.ports.output.FileStoragePort;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

/**
 * Stage 2: Parse CSV and Ingest Transactions
 * Converts raw CSV data into domain transactions
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ParseAndIngestTransactionsService {

    private final FileStoragePort fileStoragePort;
    private final CsvParserPort csvParserPort;
    private final TransactionRepositoryPort transactionRepositoryPort;
    private final ReconciliationJobRepositoryPort jobRepositoryPort;

    @Transactional
    public void parseAndIngestTransactions(ReconciliationJobId jobId) {
        log.info("Stage 2: Parsing and ingesting transactions for job: {}", jobId.getValue());

        try {
            // Load job
            ReconciliationJob job = jobRepositoryPort.findById(jobId)
                    .orElseThrow(() -> new ReconciliationJobNotFoundException(jobId));

            // Load file from storage
            byte[] fileContent = fileStoragePort.loadFile(job.getFileName());
            log.debug("Loaded file: {} ({} bytes)", job.getFileName(), fileContent.length);

            // Parse CSV
            List<TransactionImportDTO> importDTOs = csvParserPort.parseTransactionsCsv(
                    new ByteArrayInputStream(fileContent),
                    job.getFileName()
            );

            log.info("Parsed {} transactions from CSV", importDTOs.size());

            // Convert to domain objects
            List<TransactionRecord> transactions = convertToDomain(importDTOs);

            // Persist transactions
            transactionRepositoryPort.saveAll(transactions);

            log.info("Ingested {} transactions into database", transactions.size());

            // Update job with total records
            job.start(transactions.size());
            jobRepositoryPort.save(job);

        } catch (CsvParseException e) {
            log.error("CSV parsing failed at row {}: {}", e.getRowNumber(), e.getMessage());
            failJob(jobId, String.format("CSV parsing failed at row %d: %s",
                    e.getRowNumber(), e.getMessage()));
            throw e;
        } catch (Exception e) {
            log.error("Transaction ingestion failed for job: {}", jobId.getValue(), e);
            failJob(jobId, "Transaction ingestion failed: " + e.getMessage());
            throw new FileProcessingException("Failed to parse and ingest transactions", e);
        }
    }

    private List<TransactionRecord> convertToDomain(List<TransactionImportDTO> importDTOs) {
        List<TransactionRecord> transactions = new ArrayList<>();

        for (TransactionImportDTO dto : importDTOs) {
            try {
                TransactionRecord transaction = TransactionRecord.builder()
                        .externalId(dto.externalId())
                        .type(parseTransactionType(dto.type(), dto.rowNumber()))
                        .source(parseTransactionSource(dto.source(), dto.rowNumber()))
                        .amount(Money.of(dto.amount(), Currency.getInstance(dto.currency())))
                        .transactionDate(dto.transactionDate())
                        .description(dto.description())
                        .referenceNumber(dto.referenceNumber())
                        .build();

                transactions.add(transaction);

            } catch (IllegalArgumentException e) {
                throw new CsvParseException(
                        "Invalid transaction data: " + e.getMessage(),
                        dto.rowNumber(),
                        e
                );
            }
        }

        return transactions;
    }

    private TransactionType parseTransactionType(String type, int rowNumber) {
        try {
            return TransactionType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new CsvParseException(
                    "Invalid transaction type: " + type + ". Valid values: " +
                            java.util.Arrays.toString(TransactionType.values()),
                    rowNumber
            );
        }
    }

    private TransactionSource parseTransactionSource(String source, int rowNumber) {
        try {
            return TransactionSource.valueOf(source.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new CsvParseException(
                    "Invalid transaction source: " + source + ". Valid values: " +
                            java.util.Arrays.toString(TransactionSource.values()),
                    rowNumber
            );
        }
    }

    private void failJob(ReconciliationJobId jobId, String errorMessage) {
        jobRepositoryPort.findById(jobId).ifPresent(job -> {
            job.fail(errorMessage);
            jobRepositoryPort.save(job);
        });
    }
}