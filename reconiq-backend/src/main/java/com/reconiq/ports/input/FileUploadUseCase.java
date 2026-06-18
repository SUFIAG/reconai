package com.reconiq.ports.input;

import com.reconiq.domain.valueobject.IdempotencyKey;

/**
 * Input Port: File Upload
 * Handles CSV file uploads with idempotency
 *
 * ENHANCEMENTS:
 * - Batch size limits for memory safety
 * - Progress tracking for large files
 * - Enhanced validation with row limits
 */
public interface FileUploadUseCase {

    /**
     * Upload transaction file
     * @param request Upload request with idempotency key
     * @return Job ID for tracking
     */
    FileUploadResult uploadFile(FileUploadRequest request);

    /**
     * Validate file format without uploading
     * ENHANCED: Now checks row limits for memory safety
     */
    ValidationResult validateFile(byte[] content, String fileName);

    /**
     * BATCH PROCESSING: Get recommended batch size based on file size
     * Prevents OOM errors for large files
     */
    int getRecommendedBatchSize(long fileSizeBytes);

    /**
     * Upload request with idempotency support
     */
    record FileUploadRequest(
            byte[] fileContent,
            String fileName,
            String uploadedBy,
            IdempotencyKey idempotencyKey,  // Critical for retry safety
            Integer maxRowsToProcess         // Optional limit for testing
    ) {}

    record FileUploadResult(
            String jobId,
            String fileName,
            String status,
            String uploadedAt,
            int totalRows,                   // ADDED: Total rows found
            int estimatedBatches             // ADDED: Number of processing batches
    ) {}

    record ValidationResult(
            boolean valid,
            String message,
            int expectedRows,
            boolean exceedsMemoryLimit,      // ADDED: Memory safety check
            String recommendation            // ADDED: Guidance for large files
    ) {}
}