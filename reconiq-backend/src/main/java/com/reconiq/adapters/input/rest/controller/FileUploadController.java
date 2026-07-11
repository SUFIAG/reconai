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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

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

    @Value("${app.upload.profile-pictures-dir:./data/uploads/profile-pictures}")
    private String profilePicturesDir;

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

    @PostMapping(value = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload profile picture", description = "Upload a profile picture and return the URL")
    public ResponseEntity<Map<String, String>> uploadProfilePicture(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Uploading profile picture: {}", file.getOriginalFilename());

            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
            }

            // Validate file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("error", "File must be an image"));
            }

            // Validate file size (max 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(Map.of("error", "File size must not exceed 5MB"));
            }

            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(profilePicturesDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

            // Save file
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Return URL
            String fileUrl = "/uploads/profile-pictures/" + uniqueFilename;
            log.info("Profile picture uploaded successfully: {}", fileUrl);

            return ResponseEntity.ok(Map.of(
                    "url", fileUrl,
                    "filename", uniqueFilename
            ));

        } catch (IOException e) {
            log.error("Error uploading profile picture", e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to upload file"));
        }
    }

    @DeleteMapping("/profile-picture")
    @Operation(summary = "Delete profile picture", description = "Delete a profile picture file")
    public ResponseEntity<Void> deleteProfilePicture(@RequestParam String filename) {
        try {
            log.info("Deleting profile picture: {}", filename);

            // Validate filename (security check)
            if (filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
                return ResponseEntity.badRequest().build();
            }

            Path filePath = Paths.get(profilePicturesDir).resolve(filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("Profile picture deleted successfully: {}", filename);
            }

            return ResponseEntity.noContent().build();

        } catch (IOException e) {
            log.error("Error deleting profile picture", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}