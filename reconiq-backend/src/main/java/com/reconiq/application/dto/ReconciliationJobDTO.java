package com.reconiq.application.dto;

import com.reconiq.domain.enums.ReconciliationJobStatus;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Reconciliation Job DTO
 * FIXED: Added progressPercentage field
 */
@Builder
public record ReconciliationJobDTO(
        String id,
        String fileName,
        String uploadedBy,
        ReconciliationJobStatus status,
        Integer totalRecords,
        Integer processedRecords,
        Integer matchedRecords,
        Integer unmatchedRecords,
        Integer exceptionsCount,
        Double matchRate,
        Double exceptionRate,
        Double progressPercentage,  // ADDED
        String errorMessage,
        LocalDateTime startedAt,
        LocalDateTime completedAt
) {}