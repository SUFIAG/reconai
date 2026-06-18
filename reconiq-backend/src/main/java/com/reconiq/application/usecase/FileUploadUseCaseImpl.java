package com.reconiq.application.usecase;

import com.reconiq.application.exception.FileProcessingException;
import com.reconiq.application.exception.DuplicateRequestException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.input.FileUploadUseCase;
import com.reconiq.ports.output.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * PHASE 4: File Upload Use Case Implementation
 * Stage 1 of Reconciliation Pipeline
 *
 * ENHANCEMENTS:
 * - Idempotency for retry safety
 * - Audit logging for compliance
 * - Batch size recommendations
 * - Memory-safe validation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadUseCaseImpl implements FileUploadUseCase {

    private final FileStoragePort fileStoragePort;
    private final ReconciliationJobRepositoryPort jobRepositoryPort;
    private final CsvParserPort csvParserPort;
    private final AuditLogPort auditLogPort;

    private static final int MAX_FILE_SIZE_MB = 50;
    private static final int MAX_ROWS_WARNING = 100_000;
    private static final int BYTES_PER_MB = 1024 * 1024;

    @Override
    @Transactional
    public FileUploadResult uploadFile(FileUploadRequest request) {
        log.info("Stage 1 - File Upload: {} by user: {} [idempotency: {}]",
                request.fileName(),
                request.uploadedBy(),
                request.idempotencyKey().getValue());

        // 🔐 IDEMPOTENCY CHECK: Prevent duplicate uploads
        checkIdempotency(request.idempotencyKey());

        // ✅ VALIDATION
        ValidationResult validation = validateFile(request.fileContent(), request.fileName());
        if (!validation.valid()) {
            throw new FileProcessingException("File validation failed: " + validation.message());
        }

        try {
            // 💾 STORE FILE
            String storedFileName = fileStoragePort.storeFile(
                    request.fileContent(),
                    request.fileName()
            );
            log.debug("File stored: {} -> {}", request.fileName(), storedFileName);

            // 📊 CREATE RECONCILIATION JOB
            ReconciliationJob job = ReconciliationJob.builder()
                    .fileName(storedFileName)
                    .uploadedBy(request.uploadedBy())
                    .build();

            ReconciliationJob savedJob = jobRepositoryPort.save(job);
            log.info("Reconciliation job created: {} (status: PENDING)", savedJob.getId().getValue());

            // 📝 AUDIT LOG
            auditLogPort.log(new AuditLogPort.AuditEntry(
                    java.util.UUID.randomUUID().toString(),
                    "ReconciliationJob",
                    savedJob.getId().getValue(),
                    "FILE_UPLOADED",
                    request.uploadedBy(),
                    null, // IP will be added by infrastructure
                    null, // No before state
                    java.util.Map.of(
                            "fileName", request.fileName(),
                            "storedFileName", storedFileName,
                            "fileSize", request.fileContent().length,
                            "expectedRows", validation.expectedRows()
                    ),
                    java.util.Map.of("idempotencyKey", request.idempotencyKey().getValue()),
                    LocalDateTime.now()
            ));

            // 📤 RETURN RESULT
            int estimatedBatches = calculateBatches(validation.expectedRows());
            return new FileUploadResult(
                    savedJob.getId().getValue(),
                    request.fileName(),
                    "PENDING",
                    LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME),
                    validation.expectedRows(),
                    estimatedBatches
            );

        } catch (Exception e) {
            log.error("File upload failed: {}", request.fileName(), e);
            throw new FileProcessingException("Failed to upload file: " + request.fileName(), e);
        }
    }

    @Override
    public ValidationResult validateFile(byte[] content, String fileName) {
        // Basic validation
        if (fileName == null || fileName.isBlank()) {
            return new ValidationResult(false, "File name cannot be empty", 0, false, null);
        }

        if (content == null || content.length == 0) {
            return new ValidationResult(false, "File content cannot be empty", 0, false, null);
        }

        if (!fileName.toLowerCase().endsWith(".csv")) {
            return new ValidationResult(false, "Only CSV files are supported", 0, false, null);
        }

        // Size validation
        int maxSizeBytes = MAX_FILE_SIZE_MB * BYTES_PER_MB;
        if (content.length > maxSizeBytes) {
            return new ValidationResult(
                    false,
                    String.format("File size exceeds maximum limit of %dMB", MAX_FILE_SIZE_MB),
                    0,
                    true,
                    "Consider splitting the file into smaller chunks"
            );
        }

        // CSV structure validation
        try (java.io.ByteArrayInputStream inputStream = new java.io.ByteArrayInputStream(content)) {
            CsvParserPort.CsvValidationResult csvValidation = csvParserPort.validateCsvFormat(inputStream);

            if (!csvValidation.valid()) {
                return new ValidationResult(
                        false,
                        csvValidation.message(),
                        csvValidation.estimatedRows(),
                        false,
                        null
                );
            }

            // Memory safety check
            boolean exceedsMemoryLimit = csvValidation.estimatedRows() > MAX_ROWS_WARNING;
            String recommendation = exceedsMemoryLimit ?
                    "Large file detected. Processing will use batch mode for memory efficiency." : null;

            return new ValidationResult(
                    true,
                    "File validation successful",
                    csvValidation.estimatedRows(),
                    exceedsMemoryLimit,
                    recommendation
            );

        } catch (Exception e) {
            log.error("CSV validation failed", e);
            return new ValidationResult(
                    false,
                    "Failed to validate CSV format: " + e.getMessage(),
                    0,
                    false,
                    null
            );
        }
    }

    @Override
    public int getRecommendedBatchSize(long fileSizeBytes) {
        // Heuristic: ~1000 rows per MB for typical transaction CSV
        long fileSizeMB = fileSizeBytes / BYTES_PER_MB;
        int estimatedRows = (int) (fileSizeMB * 1000);

        if (estimatedRows < 1000) return 500;
        if (estimatedRows < 10_000) return 1000;
        if (estimatedRows < 50_000) return 2000;
        return 5000; // Large files
    }

    private void checkIdempotency(IdempotencyKey key) {
        jobRepositoryPort.findByIdempotencyKey(key).ifPresent(existingJob -> {
            log.warn("Duplicate upload request detected [idempotency: {}]", key.getValue());
            throw new DuplicateRequestException(
                    "File upload already processed with this idempotency key. Job ID: " +
                            existingJob.getId().getValue()
            );
        });
    }

    private int calculateBatches(int totalRows) {
        int batchSize = 1000; // From application.yaml
        return (int) Math.ceil((double) totalRows / batchSize);
    }
}