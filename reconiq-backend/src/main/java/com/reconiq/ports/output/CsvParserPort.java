package com.reconiq.ports.output;

import com.reconiq.application.dto.TransactionImportDTO;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Stream;

/**
 * Output Port: CSV Parsing
 * Anti-corruption layer for CSV files
 *
 * ENHANCEMENTS:
 * - Streaming API for memory-efficient parsing
 * - Batch processing support
 * - Enhanced error reporting
 */
public interface CsvParserPort {

    /**
     * Parse CSV file into transaction DTOs
     * @throws CsvParseException if parsing fails
     */
    List<TransactionImportDTO> parseTransactionsCsv(InputStream inputStream, String fileName);

    /**
     * BATCH PROCESSING: Stream CSV rows for memory-efficient parsing
     * Use try-with-resources to ensure stream is closed
     *
     * Example:
     * try (Stream<TransactionImportDTO> stream = parser.streamTransactionsCsv(input, fileName)) {
     *     stream
     *         .filter(dto -> dto.amount() != null)
     *         .forEach(dto -> processTransaction(dto));
     * }
     */
    Stream<TransactionImportDTO> streamTransactionsCsv(InputStream inputStream, String fileName);

    /**
     * Parse in batches for controlled memory usage
     * @param batchSize Number of rows per batch
     * @return List of batches
     */
    List<List<TransactionImportDTO>> parseInBatches(
            InputStream inputStream,
            String fileName,
            int batchSize
    );

    /**
     * Validate CSV format without parsing all data
     */
    CsvValidationResult validateCsvFormat(InputStream inputStream);

    /**
     * Get expected CSV headers
     */
    List<String> getExpectedHeaders();

    /**
     * Enhanced validation result with detailed error information
     */
    record CsvValidationResult(
            boolean valid,
            String message,
            int headerCount,
            int estimatedRows,
            List<String> missingHeaders,     // ADDED: Missing required headers
            List<ParsingError> errors        // ADDED: Row-level errors
    ) {}

    record ParsingError(
            int rowNumber,
            String columnName,
            String errorMessage,
            String actualValue
    ) {}
}