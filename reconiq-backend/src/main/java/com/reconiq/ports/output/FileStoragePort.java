package com.reconiq.ports.output;

import java.io.InputStream;
import java.nio.file.Path;

/**
 * Output Port: File Storage
 * Supports local filesystem and cloud storage (S3)
 */
public interface FileStoragePort {

    /**
     * Store file securely
     * Returns unique filename (hash-based)
     */
    String storeFile(byte[] content, String originalFileName);

    String storeFile(InputStream inputStream, String originalFileName);

    /**
     * Load file content
     * @throws FileNotFoundException if file doesn't exist
     */
    byte[] loadFile(String fileName);

    InputStream loadFileAsStream(String fileName);

    /**
     * Delete file (for cleanup)
     */
    void deleteFile(String fileName);

    /**
     * Get file path (for direct access)
     */
    Path getFilePath(String fileName);

    /**
     * Check file existence
     */
    boolean fileExists(String fileName);

    /**
     * Get file metadata
     */
    FileMetadata getFileMetadata(String fileName);

    record FileMetadata(
            String fileName,
            long sizeInBytes,
            String contentType,
            String uploadedAt,
            String checksum
    ) {}
}