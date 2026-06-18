package com.reconiq.application.usecase;

import com.reconiq.application.exception.FileProcessingException;
import com.reconiq.application.exception.InvalidFileFormatException;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.ports.input.UploadFilePort;
import com.reconiq.ports.output.FileStoragePort;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stage 1: File Upload
 * Validates and stores uploaded file, creates reconciliation job
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UploadFileService implements UploadFilePort {

    private final FileStoragePort fileStoragePort;
    private final ReconciliationJobRepositoryPort jobRepositoryPort;

    @Override
    @Transactional
    public ReconciliationJob uploadFile(byte[] fileContent, String fileName, String uploadedBy) {
        log.info("Stage 1: Uploading file: {} by user: {}", fileName, uploadedBy);

        // Validate file
        validateFile(fileName, fileContent);

        try {
            // Store file
            String storedFileName = fileStoragePort.storeFile(fileContent, fileName);
            log.debug("File stored successfully: {}", storedFileName);

            // Create reconciliation job (PENDING state)
            ReconciliationJob job = ReconciliationJob.builder()
                    .fileName(storedFileName)
                    .uploadedBy(uploadedBy)
                    .build();

            // Save job
            ReconciliationJob savedJob = jobRepositoryPort.save(job);
            log.info("Reconciliation job created: {} (status: PENDING)", savedJob.getId().getValue());

            return savedJob;

        } catch (Exception e) {
            log.error("Failed to upload file: {}", fileName, e);
            throw new FileProcessingException("Failed to upload file: " + fileName, e);
        }
    }

    private void validateFile(String fileName, byte[] content) {
        if (fileName == null || fileName.isBlank()) {
            throw new InvalidFileFormatException("File name cannot be empty");
        }

        if (content == null || content.length == 0) {
            throw new InvalidFileFormatException("File content cannot be empty");
        }

        if (!fileName.toLowerCase().endsWith(".csv")) {
            throw new InvalidFileFormatException("Only CSV files are supported");
        }

        // Check file size (50MB max)
        int maxSize = 50 * 1024 * 1024;
        if (content.length > maxSize) {
            throw new InvalidFileFormatException("File size exceeds maximum limit of 50MB");
        }
    }
}