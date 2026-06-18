package com.reconiq.adapters.input.rest.controller;

import com.reconiq.application.dto.ReconciliationJobDTO;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.ports.input.FileUploadUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * PHASE 7: File Upload REST Controller
 * Handles CSV file uploads for reconciliation
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "CSV file upload operations")
public class FileUploadController {

    private final FileUploadUseCase fileUploadUseCase;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload CSV file", description = "Upload transaction CSV file for reconciliation")
    public ResponseEntity<FileUploadUseCase.FileUploadResult> uploadFile(
            @RequestParam("file") @NotNull MultipartFile file,
            @RequestParam(value = "uploadedBy", defaultValue = "anonymous") String uploadedBy,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyValue
    ) {
        log.info("File upload request: {} by user: {}", file.getOriginalFilename(), uploadedBy);

        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Generate or use provided idempotency key
            IdempotencyKey idempotencyKey = idempotencyKeyValue != null ?
                    IdempotencyKey.of(idempotencyKeyValue) :
                    IdempotencyKey.generate();

            // Create upload request
            FileUploadUseCase.FileUploadRequest request = new FileUploadUseCase.FileUploadRequest(
                    file.getBytes(),
                    file.getOriginalFilename(),
                    uploadedBy,
                    idempotencyKey,
                    null  // No maxRowsToProcess limit
            );

            // Execute upload
            FileUploadUseCase.FileUploadResult result = fileUploadUseCase.uploadFile(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(result);

        } catch (Exception e) {
            log.error("File upload failed: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("File upload failed: " + e.getMessage(), e);
        }
    }

    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Validate CSV file", description = "Validate CSV file format without uploading")
    public ResponseEntity<FileUploadUseCase.ValidationResult> validateFile(
            @RequestParam("file") @NotNull MultipartFile file
    ) {
        log.info("File validation request: {}", file.getOriginalFilename());

        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            FileUploadUseCase.ValidationResult result = fileUploadUseCase.validateFile(
                    file.getBytes(),
                    file.getOriginalFilename()
            );

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            log.error("File validation failed: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("File validation failed: " + e.getMessage(), e);
        }
    }
}