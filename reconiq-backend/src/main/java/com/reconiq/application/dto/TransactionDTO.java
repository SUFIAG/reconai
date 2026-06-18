package com.reconiq.application.dto;

import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.enums.TransactionSource;
import com.reconiq.domain.enums.TransactionType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record TransactionDTO(
        String id,
        String externalId,
        TransactionType type,
        TransactionSource source,
        BigDecimal amount,
        String currency,
        LocalDate transactionDate,
        String description,
        String referenceNumber,
        TransactionStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}