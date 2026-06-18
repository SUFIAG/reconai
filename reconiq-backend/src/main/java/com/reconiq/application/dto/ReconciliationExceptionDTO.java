package com.reconiq.application.dto;

import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.enums.ExceptionType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for Reconciliation Exceptions (domain concept)
 * NOT to be confused with error responses
 */
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReconciliationExceptionDTO(
        String id,
        String transactionId,
        ExceptionType type,
        ExceptionSeverity severity,
        String description,
        BigDecimal financialImpact,
        String currency,
        ExceptionStatus status,
        String assignedTo,
        String resolutionNotes,
        AIExplanationDTO aiExplanation,
        LocalDateTime detectedAt,
        LocalDateTime resolvedAt
) {}