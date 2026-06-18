package com.reconiq.adapters.output.storage;

import com.reconiq.config.properties.StorageProperties;
import com.reconiq.ports.output.FileStoragePort;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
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
 * PHASE 5: Local File Storage Adapter
 * Enhanced with all missing methods and hash-based naming
 */
@Slf4j
@Component
@Primary
@RequiredArgsConstructor
public class LocalFileStorageAdapter implements FileStoragePort {

    private final StorageProperties storageProperties;
    private Path rootLocation;

    @PostConstruct
    public void init() {
        this.rootLocation = Paths.get(storageProperties.getUploadDir());
        try {
            Files.createDirectories(rootLocation);
            log.info("Storage location initialized: {}", rootLocation.toAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    @Override
    public String storeFile(byte[] content, String originalFileName) {
        try {
            String storedFileName = generateUniqueFileName(originalFileName, content);
            Path destinationFile = rootLocation.resolve(storedFileName).normalize().toAbsolutePath();

            // Security check: prevent path traversal
            if (!destinationFile.getParent().equals(rootLocation.toAbsolutePath())) {
                throw new SecurityException("Cannot store file outside current directory");
            }

            Files.write(destinationFile, content);
            log.info("File stored: {} -> {}", originalFileName, storedFileName);
            return storedFileName;

        } catch (IOException e) {
            log.error("Failed to store file: {}", originalFileName, e);
            throw new RuntimeException("Failed to store file: " + originalFileName, e);
        }
    }

    @Override
    public String storeFile(InputStream inputStream, String originalFileName) {
        try {
            // Read content for hash generation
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
            Path file = rootLocation.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!file.startsWith(rootLocation)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            if (!Files.exists(file)) {
                throw new java.io.FileNotFoundException("File not found: " + fileName);
            }

            return Files.readAllBytes(file);

        } catch (IOException e) {
            log.error("Failed to load file: {}", fileName, e);
            throw new RuntimeException("Failed to load file: " + fileName, e);
        }
    }

    @Override
    public InputStream loadFileAsStream(String fileName) {
        try {
            Path file = rootLocation.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!file.startsWith(rootLocation)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            if (!Files.exists(file)) {
                throw new java.io.FileNotFoundException("File not found: " + fileName);
            }

            return Files.newInputStream(file);

        } catch (IOException e) {
            log.error("Failed to load file stream: {}", fileName, e);
            throw new RuntimeException("Failed to load file stream: " + fileName, e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        try {
            Path file = rootLocation.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!file.startsWith(rootLocation)) {
                throw new SecurityException("Invalid file path: " + fileName);
            }

            Files.deleteIfExists(file);
            log.info("File deleted: {}", fileName);

        } catch (IOException e) {
            log.error("Failed to delete file: {}", fileName, e);
            throw new RuntimeException("Failed to delete file: " + fileName, e);
        }
    }

    @Override
    public Path getFilePath(String fileName) {
        Path filePath = rootLocation.resolve(fileName).normalize();

        // Security check: prevent path traversal
        if (!filePath.startsWith(rootLocation)) {
            throw new SecurityException("Invalid file path: " + fileName);
        }

        return filePath;
    }

    @Override
    public boolean fileExists(String fileName) {
        try {
            Path file = rootLocation.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!file.startsWith(rootLocation)) {
                return false;
            }

            return Files.exists(file);

        } catch (Exception e) {
            log.error("Error checking file existence: {}", fileName, e);
            return false;
        }
    }

    @Override
    public FileMetadata getFileMetadata(String fileName) {
        try {
            Path filePath = rootLocation.resolve(fileName).normalize();

            // Security check: prevent path traversal
            if (!filePath.startsWith(rootLocation)) {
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

    private String generateUniqueFileName(String originalFileName, byte[] content) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String hash = calculateChecksum(content);
        String extension = getFileExtension(originalFileName);

        return String.format("%s_%s%s", timestamp, hash.substring(0, 12), extension);
    }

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
            // Fallback to timestamp-based naming
            return String.valueOf(System.currentTimeMillis());
        }
    }
}