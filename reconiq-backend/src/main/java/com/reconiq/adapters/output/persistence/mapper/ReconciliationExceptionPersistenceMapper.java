package com.reconiq.adapters.output.persistence.mapper;

import com.reconiq.adapters.output.persistence.entity.ReconciliationExceptionEntity;
import com.reconiq.domain.model.reconciliation.AIExplanation;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.TransactionId;
import org.mapstruct.*;

import java.util.Currency;
import java.util.List;

/**
 * Reconciliation Exception Persistence Mapper using MapStruct
 * FIXED: Parameter order matches domain reconstitute method
 */
@Mapper(componentModel = "spring")
public interface ReconciliationExceptionPersistenceMapper {

    /**
     * Map domain model to JPA entity
     */
    @Mapping(target = "id", expression = "java(domain.getId().getValue())")
    @Mapping(target = "transactionId", expression = "java(domain.getTransactionId().getValue())")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "severity", source = "severity")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "financialImpact", expression = "java(extractFinancialImpact(domain.getFinancialImpact()))")
    @Mapping(target = "financialImpactCurrency", expression = "java(extractCurrency(domain.getFinancialImpact()))")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "assignedTo", source = "assignedTo")
    @Mapping(target = "resolutionNotes", source = "resolutionNotes")
    @Mapping(target = "aiCause", expression = "java(extractAICause(domain.getAiExplanation()))")
    @Mapping(target = "aiExplanation", expression = "java(extractAIExplanation(domain.getAiExplanation()))")
    @Mapping(target = "aiSuggestedAction", expression = "java(extractAISuggestedAction(domain.getAiExplanation()))")
    @Mapping(target = "aiConfidence", expression = "java(extractAIConfidence(domain.getAiExplanation()))")
    @Mapping(target = "aiGeneratedAt", expression = "java(extractAIGeneratedAt(domain.getAiExplanation()))")
    @Mapping(target = "detectedAt", source = "detectedAt")
    @Mapping(target = "resolvedAt", source = "resolvedAt")
    @Mapping(target = "version", ignore = true)
    ReconciliationExceptionEntity toEntity(ReconciliationException domain);

    /**
     * Reconstitute domain model from JPA entity
     * FIXED: Parameter order matches reconstitute(aiExplanation, detectedAt, resolvedAt)
     */
    default ReconciliationException toDomain(ReconciliationExceptionEntity entity) {
        if (entity == null) {
            return null;
        }

        // Build AI Explanation if present
        AIExplanation aiExplanation = null;
        if (entity.getAiCause() != null) {
            aiExplanation = AIExplanation.builder()
                    .cause(entity.getAiCause())
                    .explanation(entity.getAiExplanation())
                    .suggestedAction(entity.getAiSuggestedAction())
                    .confidence(entity.getAiConfidence())
                    .generatedAt(entity.getAiGeneratedAt())
                    .build();
        }

        // Build Money if present
        Money financialImpact = null;
        if (entity.getFinancialImpact() != null && entity.getFinancialImpactCurrency() != null) {
            financialImpact = Money.of(
                    entity.getFinancialImpact(),
                    Currency.getInstance(entity.getFinancialImpactCurrency())
            );
        }

        // FIXED: Parameter order matches reconstitute method
        return ReconciliationException.reconstitute(
                ExceptionId.of(entity.getId()),
                TransactionId.of(entity.getTransactionId()),
                entity.getType(),
                entity.getSeverity(),
                entity.getDescription(),
                financialImpact,
                entity.getStatus(),
                entity.getAssignedTo(),
                entity.getResolutionNotes(),
                aiExplanation,          // AIExplanation
                entity.getDetectedAt(), // LocalDateTime
                entity.getResolvedAt()  // LocalDateTime
        );
    }

    default List<ReconciliationException> toDomainList(List<ReconciliationExceptionEntity> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::toDomain)
                .toList();
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    default java.math.BigDecimal extractFinancialImpact(Money money) {
        return money != null ? money.getAmount() : null;
    }

    default String extractCurrency(Money money) {
        return money != null ? money.getCurrencyCode() : null;
    }

    default String extractAICause(AIExplanation explanation) {
        return explanation != null ? explanation.getCause() : null;
    }

    default String extractAIExplanation(AIExplanation explanation) {
        return explanation != null ? explanation.getExplanation() : null;
    }

    default String extractAISuggestedAction(AIExplanation explanation) {
        return explanation != null ? explanation.getSuggestedAction() : null;
    }

    default Double extractAIConfidence(AIExplanation explanation) {
        return explanation != null ? explanation.getConfidence() : null;
    }

    default java.time.LocalDateTime extractAIGeneratedAt(AIExplanation explanation) {
        return explanation != null ? explanation.getGeneratedAt() : null;
    }
}