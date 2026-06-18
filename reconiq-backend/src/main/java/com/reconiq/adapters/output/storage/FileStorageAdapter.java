package com.reconiq.adapters.output.storage;

import com.reconiq.ports.output.FileStoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;

/**
 * PHASE 5: File Storage Adapter
 * Local filesystem implementation (can be extended to S3)
 *
 * FEATURES:
 * - Hash-based unique filenames
 * - Safe file operations
 * - Metadata tracking
 * - Checksum validation
 */
@Slf4j
@Component
public class FileStorageAdapter implements FileStoragePort {

    private final Path uploadDirectory;

    public FileStorageAdapter(@Value("${reconiq.storage.upload-dir:./data/uploads}") String uploadDir) {
        this.uploadDirectory = Paths.get(uploadDir).toAbsolutePath().normalize();
        initializeStorage();
    }

    private void initializeStorage() {
        try {
            Files.createDirectories(uploadDirectory);
            log.info("File storage initialized: {}", uploadDirectory);
        } catch (IOException e) {
            log.error("Failed to create upload directory: {}", uploadDirectory, e);
            throw new RuntimeException("Failed to initialize file storage", e);
        }
    }

    @Override
    public String storeFile(byte[] content, String originalFileName) {
        try {
            // Generate unique filename using SHA-256 hash
            String hash = calculateChecksum(content);
            String extension = getFileExtension(originalFileName);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String storedFileName = String.format("%s_%s%s", timestamp, hash.substring(0, 12), extension);

            // Resolve target location
            Path targetLocation = uploadDirectory.resolve(storedFileName);

            // Write file
            Files.write(targetLocation, content);
            log.info("File stored: {} -> {}", originalFileName, storedFileName);

            return storedFileName;

        } catch (Exception e) {
            log.error("Failed to store file: {}", originalFileName, e);
            throw new RuntimeException("Failed to store file: " + originalFileName, e);
        }
    }

    @Override
    public String storeFile(InputStream inputStream, String originalFileName) {
        try {
            // Read all bytes (for checksum calculation)
            byte[] content = inputStream.readAllBytes();
            return storeFile(content, originalFileName);

        } catch (IOException e) {
            log.error("Failed to read input stream for file: {}", originalFileName, e);
            throw new RuntimeException("Failed to store file: " + originalFileName, e);
        }
    }

    @Override
    public byte[] loadFile(String fileName) {
        try {
            Path filePath = uploadDirectory.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!filePath.startsWith(uploadDirectory)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            if (!Files.exists(filePath)) {
                throw new java.io.FileNotFoundException("File not found: " + fileName);
            }

            return Files.readAllBytes(filePath);

        } catch (IOException e) {
            log.error("Failed to load file: {}", fileName, e);
            throw new RuntimeException("Failed to load file: " + fileName, e);
        }
    }

    @Override
    public InputStream loadFileAsStream(String fileName) {
        try {
            Path filePath = uploadDirectory.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!filePath.startsWith(uploadDirectory)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            if (!Files.exists(filePath)) {
                throw new java.io.FileNotFoundException("File not found: " + fileName);
            }

            return Files.newInputStream(filePath);

        } catch (IOException e) {
            log.error("Failed to load file stream: {}", fileName, e);
            throw new RuntimeException("Failed to load file stream: " + fileName, e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        try {
            Path filePath = uploadDirectory.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!filePath.startsWith(uploadDirectory)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            Files.deleteIfExists(filePath);
            log.info("File deleted: {}", fileName);

        } catch (IOException e) {
            log.error("Failed to delete file: {}", fileName, e);
            throw new RuntimeException("Failed to delete file: " + fileName, e);
        }
    }

    @Override
    public Path getFilePath(String fileName) {
        Path filePath = uploadDirectory.resolve(fileName).normalize();

        // Security check: prevent path traversal
        if (!filePath.startsWith(uploadDirectory)) {
            throw new SecurityException("Invalid file path: " + fileName);
        }

        return filePath;
    }

    @Override
    public boolean fileExists(String fileName) {
        try {
            Path filePath = uploadDirectory.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!filePath.startsWith(uploadDirectory)) {
                return false;
            }

            return Files.exists(filePath);

        } catch (Exception e) {
            log.error("Error checking file existence: {}", fileName, e);
            return false;
        }
    }

    @Override
    public FileMetadata getFileMetadata(String fileName) {
        try {
            Path filePath = uploadDirectory.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!filePath.startsWith(uploadDirectory)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            if (!Files.exists(filePath)) {
                throw new java.io.FileNotFoundException("File not found: " + fileName);
            }

            long sizeInBytes = Files.size(filePath);
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }

            // Get file creation time
            LocalDateTime uploadedAt = LocalDateTime.ofInstant(
                    Files.getLastModifiedTime(filePath).toInstant(),
                    java.time.ZoneId.systemDefault()
            );

            // Calculate checksum
            byte[] content = Files.readAllBytes(filePath);
            String checksum = calculateChecksum(content);

            return new FileMetadata(
                    fileName,
                    sizeInBytes,
                    contentType,
                    uploadedAt.format(DateTimeFormatter.ISO_DATE_TIME),
                    checksum
            );

        } catch (IOException e) {
            log.error("Failed to get file metadata: {}", fileName, e);
            throw new RuntimeException("Failed to get file metadata: " + fileName, e);
        }
    }

    // ============================================
    // PRIVATE HELPER METHODS
    // ============================================

    private String getFileExtension(String fileName) {
        int lastIndexOf = fileName.lastIndexOf(".");
        if (lastIndexOf == -1) {
            return "";
        }
        return fileName.substring(lastIndexOf);
    }

    private String calculateChecksum(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            log.error("Failed to calculate checksum", e);
            throw new RuntimeException("Failed to calculate checksum", e);
        }
    }
}