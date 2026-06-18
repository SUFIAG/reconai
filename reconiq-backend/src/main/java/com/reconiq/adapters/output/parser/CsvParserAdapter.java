package com.reconiq.adapters.output.parser;

import com.reconiq.application.dto.TransactionImportDTO;
import com.reconiq.application.exception.CsvParseException;
import com.reconiq.ports.output.CsvParserPort;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * PHASE 5: CSV Parser Adapter
 * Implements streaming CSV parsing with Apache Commons CSV
 *
 * FEATURES:
 * - Memory-efficient streaming
 * - Batch processing support
 * - Detailed error reporting
 * - Format validation
 */
@Slf4j
@Component
public class CsvParserAdapter implements CsvParserPort {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final String[] EXPECTED_HEADERS = {
            "externalId", "type", "source", "amount", "currency",
            "transactionDate", "description", "referenceNumber"
    };

    @Override
    public List<TransactionImportDTO> parseTransactionsCsv(InputStream inputStream, String fileName) {
        log.info("Parsing CSV file: {}", fileName);

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader, createCsvFormat())) {

            List<TransactionImportDTO> transactions = new ArrayList<>();
            int rowNumber = 1; // Start from 1 (header is row 0)

            for (CSVRecord record : csvParser) {
                rowNumber++;
                try {
                    TransactionImportDTO dto = parseRecord(record, rowNumber);
                    transactions.add(dto);
                } catch (Exception e) {
                    log.error("Error parsing row {}: {}", rowNumber, e.getMessage());
                    throw new CsvParseException(
                            String.format("Failed to parse row %d: %s", rowNumber, e.getMessage()),
                            e
                    );
                }
            }

            log.info("Successfully parsed {} transactions from {}", transactions.size(), fileName);
            return transactions;

        } catch (Exception e) {
            log.error("Failed to parse CSV file: {}", fileName, e);
            throw new CsvParseException("Failed to parse CSV file: " + fileName, e);
        }
    }

    @Override
    public Stream<TransactionImportDTO> streamTransactionsCsv(InputStream inputStream, String fileName) {
        log.info("Streaming CSV file: {}", fileName);

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            CSVParser csvParser = new CSVParser(reader, createCsvFormat());

            // Convert CSVParser iterable to stream
            Stream<CSVRecord> recordStream = StreamSupport.stream(csvParser.spliterator(), false);

            // Track row number
            final int[] rowNumber = {1}; // Start from 1 (header is row 0)

            return recordStream
                    .map(record -> {
                        rowNumber[0]++;
                        try {
                            return parseRecord(record, rowNumber[0]);
                        } catch (Exception e) {
                            log.error("Error parsing row {}: {}", rowNumber[0], e.getMessage());
                            throw new CsvParseException(
                                    String.format("Failed to parse row %d: %s", rowNumber[0], e.getMessage()),
                                    e
                            );
                        }
                    })
                    .onClose(() -> {
                        try {
                            csvParser.close();
                            reader.close();
                        } catch (Exception e) {
                            log.error("Error closing CSV parser", e);
                        }
                    });

        } catch (Exception e) {
            log.error("Failed to stream CSV file: {}", fileName, e);
            throw new CsvParseException("Failed to stream CSV file: " + fileName, e);
        }
    }

    @Override
    public List<List<TransactionImportDTO>> parseInBatches(
            InputStream inputStream,
            String fileName,
            int batchSize
    ) {
        log.info("Parsing CSV file in batches of {}: {}", batchSize, fileName);

        List<List<TransactionImportDTO>> batches = new ArrayList<>();
        List<TransactionImportDTO> currentBatch = new ArrayList<>();

        try (Stream<TransactionImportDTO> stream = streamTransactionsCsv(inputStream, fileName)) {
            stream.forEach(dto -> {
                currentBatch.add(dto);
                if (currentBatch.size() >= batchSize) {
                    batches.add(new ArrayList<>(currentBatch));
                    currentBatch.clear();
                }
            });

            // Add remaining items
            if (!currentBatch.isEmpty()) {
                batches.add(currentBatch);
            }

            log.info("Parsed {} batches from {}", batches.size(), fileName);
            return batches;

        } catch (Exception e) {
            log.error("Failed to parse CSV in batches: {}", fileName, e);
            throw new CsvParseException("Failed to parse CSV in batches: " + fileName, e);
        }
    }

    @Override
    public CsvValidationResult validateCsvFormat(InputStream inputStream) {
        log.debug("Validating CSV format");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
             CSVParser csvParser = new CSVParser(reader, createCsvFormat())) {

            // Check headers
            List<String> actualHeaders = csvParser.getHeaderNames();
            List<String> missingHeaders = new ArrayList<>();

            for (String expectedHeader : EXPECTED_HEADERS) {
                if (!actualHeaders.contains(expectedHeader)) {
                    missingHeaders.add(expectedHeader);
                }
            }

            if (!missingHeaders.isEmpty()) {
                return new CsvValidationResult(
                        false,
                        "Missing required headers: " + String.join(", ", missingHeaders),
                        actualHeaders.size(),
                        0,
                        missingHeaders,
                        List.of()
                );
            }

            // Count rows and validate format
            List<ParsingError> errors = new ArrayList<>();
            int rowCount = 0;
            int rowNumber = 1;

            for (CSVRecord record : csvParser) {
                rowNumber++;
                rowCount++;

                // Validate first 10 rows for format issues
                if (rowCount <= 10) {
                    try {
                        validateRecord(record, rowNumber);
                    } catch (Exception e) {
                        errors.add(new ParsingError(
                                rowNumber,
                                "N/A",
                                e.getMessage(),
                                "N/A"
                        ));
                    }
                }
            }

            boolean valid = errors.isEmpty();
            String message = valid ?
                    "CSV format is valid" :
                    String.format("Found %d validation errors in first 10 rows", errors.size());

            return new CsvValidationResult(
                    valid,
                    message,
                    actualHeaders.size(),
                    rowCount,
                    List.of(),
                    errors
            );

        } catch (Exception e) {
            log.error("CSV validation failed", e);
            return new CsvValidationResult(
                    false,
                    "Failed to validate CSV: " + e.getMessage(),
                    0,
                    0,
                    List.of(),
                    List.of()
            );
        }
    }

    @Override
    public List<String> getExpectedHeaders() {
        return List.of(EXPECTED_HEADERS);
    }

    // ============================================
    // PRIVATE HELPER METHODS
    // ============================================

    private CSVFormat createCsvFormat() {
        return CSVFormat.DEFAULT.builder()
                .setHeader(EXPECTED_HEADERS)
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();
    }

    private TransactionImportDTO parseRecord(CSVRecord record, int rowNumber) {
        try {
            String externalId = getRequiredField(record, "externalId", rowNumber);
            String type = getRequiredField(record, "type", rowNumber);
            String source = getRequiredField(record, "source", rowNumber);
            String amountStr = getRequiredField(record, "amount", rowNumber);
            String currency = getRequiredField(record, "currency", rowNumber);
            String dateStr = getRequiredField(record, "transactionDate", rowNumber);
            String description = record.get("description");
            String referenceNumber = record.get("referenceNumber");

            // Parse amount
            BigDecimal amount = parseAmount(amountStr, rowNumber);

            // Parse date
            LocalDate transactionDate = parseDate(dateStr, rowNumber);

            return TransactionImportDTO.builder()
                    .externalId(externalId)
                    .type(type)
                    .source(source)
                    .amount(amount)
                    .currency(currency)
                    .transactionDate(transactionDate)
                    .description(description)
                    .referenceNumber(referenceNumber)
                    .rowNumber(rowNumber)
                    .build();

        } catch (Exception e) {
            throw new CsvParseException(
                    String.format("Row %d: %s", rowNumber, e.getMessage()),
                    e
            );
        }
    }

    private void validateRecord(CSVRecord record, int rowNumber) {
        getRequiredField(record, "externalId", rowNumber);
        getRequiredField(record, "type", rowNumber);
        getRequiredField(record, "source", rowNumber);

        String amountStr = getRequiredField(record, "amount", rowNumber);
        parseAmount(amountStr, rowNumber);

        getRequiredField(record, "currency", rowNumber);

        String dateStr = getRequiredField(record, "transactionDate", rowNumber);
        parseDate(dateStr, rowNumber);
    }

    private String getRequiredField(CSVRecord record, String fieldName, int rowNumber) {
        String value = record.get(fieldName);
        if (value == null || value.trim().isEmpty()) {
            throw new CsvParseException(
                    String.format("Row %d: Required field '%s' is missing or empty", rowNumber, fieldName)
            );
        }
        return value.trim();
    }

    private BigDecimal parseAmount(String amountStr, int rowNumber) {
        try {
            // Remove common currency symbols and commas
            String cleaned = amountStr.replaceAll("[,$€£¥]", "").trim();
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new CsvParseException(
                    String.format("Row %d: Invalid amount format '%s'", rowNumber, amountStr)
            );
        }
    }

    private LocalDate parseDate(String dateStr, int rowNumber) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new CsvParseException(
                    String.format("Row %d: Invalid date format '%s'. Expected format: yyyy-MM-dd",
                            rowNumber, dateStr)
            );
        }
    }
}