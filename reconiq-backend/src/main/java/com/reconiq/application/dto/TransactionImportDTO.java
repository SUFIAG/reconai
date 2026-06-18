package com.reconiq.application.dto;

import com.reconiq.domain.enums.TransactionSource;
import com.reconiq.domain.enums.TransactionType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for importing transactions from CSV
 * Raw data before domain validation
 */
@Builder
public record TransactionImportDTO(
        String externalId,
        String type,                    // String from CSV - will be converted to enum
        String source,                  // String from CSV - will be converted to enum
        BigDecimal amount,
        String currency,                // ISO currency code
        LocalDate transactionDate,
        String description,
        String referenceNumber,
        int rowNumber                   // For error reporting
) {}