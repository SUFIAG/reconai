package com.reconiq.application.mapper;

import com.reconiq.application.dto.AIExplanationDTO;
import com.reconiq.application.dto.ReconciliationExceptionDTO;
import com.reconiq.domain.model.reconciliation.AIExplanation;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import org.mapstruct.*;

import java.util.List;

/**
 * Reconciliation Exception Mapper using MapStruct
 * Application Layer - Domain <-> DTO
 */
@Mapper(componentModel = "spring")
public interface ReconciliationExceptionMapper {

    @Mapping(target = "id", expression = "java(exception.getId().getValue())")
    @Mapping(target = "transactionId", expression = "java(exception.getTransactionId().getValue())")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "severity", source = "severity")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "financialImpact", expression = "java(exception.getFinancialImpact() != null ? exception.getFinancialImpact().getAmount() : null)")
    @Mapping(target = "currency", expression = "java(exception.getFinancialImpact() != null ? exception.getFinancialImpact().getCurrencyCode() : null)")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "assignedTo", source = "assignedTo")
    @Mapping(target = "resolutionNotes", source = "resolutionNotes")
    @Mapping(target = "aiExplanation", source = "aiExplanation")
    @Mapping(target = "detectedAt", source = "detectedAt")
    @Mapping(target = "resolvedAt", source = "resolvedAt")
    ReconciliationExceptionDTO toDTO(ReconciliationException exception);

    List<ReconciliationExceptionDTO> toDTOList(List<ReconciliationException> exceptions);

    // AI Explanation mapping
    @Mapping(target = "cause", source = "cause")
    @Mapping(target = "explanation", source = "explanation")
    @Mapping(target = "suggestedAction", source = "suggestedAction")
    @Mapping(target = "confidence", source = "confidence")
    @Mapping(target = "generatedAt", source = "generatedAt")
    AIExplanationDTO toAIExplanationDTO(AIExplanation explanation);
}