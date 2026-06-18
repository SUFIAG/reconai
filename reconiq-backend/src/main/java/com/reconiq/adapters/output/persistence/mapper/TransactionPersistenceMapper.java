package com.reconiq.adapters.output.persistence.mapper;

import com.reconiq.adapters.output.persistence.entity.TransactionEntity;
import com.reconiq.domain.model.reconciliation.MatchResult;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.Money;
import com.reconiq.domain.valueobject.TransactionId;
import org.mapstruct.*;

import java.util.Currency;
import java.util.List;

/**
 * Transaction Persistence Mapper using MapStruct
 * Maps between JPA entities and domain models
 *
 * FIXED: Removed invalid target="." mapping
 */
@Mapper(componentModel = "spring")
public interface TransactionPersistenceMapper {

    /**
     * Map domain model to JPA entity
     */
    @Mapping(target = "id", expression = "java(domain.getId().getValue())")
    @Mapping(target = "idempotencyKey", expression = "java(domain.getIdempotencyKey().getValue())")
    @Mapping(target = "externalId", source = "externalId")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "source", source = "source")
    @Mapping(target = "amount", expression = "java(domain.getAmount().getAmount())")
    @Mapping(target = "currency", expression = "java(domain.getAmount().getCurrencyCode())")
    @Mapping(target = "transactionDate", source = "transactionDate")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "referenceNumber", source = "referenceNumber")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "matchedTransactionId", expression = "java(extractMatchedTransactionId(domain.getMatchResult()))")
    @Mapping(target = "matchType", expression = "java(extractMatchType(domain.getMatchResult()))")
    @Mapping(target = "matchConfidenceScore", expression = "java(extractConfidenceScore(domain.getMatchResult()))")
    @Mapping(target = "matchReason", expression = "java(extractMatchReason(domain.getMatchResult()))")
    @Mapping(target = "matchedAt", expression = "java(extractMatchedAt(domain.getMatchResult()))")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    @Mapping(target = "createdBy", source = "createdBy")
    @Mapping(target = "version", ignore = true)
    TransactionEntity toEntity(TransactionRecord domain);

    /**
     * Reconstitute domain model from JPA entity
     * Uses custom default method since MapStruct can't handle complex reconstitution
     */
    default TransactionRecord toDomain(TransactionEntity entity) {
        if (entity == null) {
            return null;
        }

        // Build match result if present
        MatchResult matchResult = null;
        if (entity.getMatchedTransactionId() != null) {
            matchResult = MatchResult.builder()
                    .sourceTransactionId(TransactionId.of(entity.getId()))
                    .targetTransactionId(TransactionId.of(entity.getMatchedTransactionId()))
                    .matchType(entity.getMatchType())
                    .confidenceScore(entity.getMatchConfidenceScore() != null ? entity.getMatchConfidenceScore() : 0.0)
                    .matchReason(entity.getMatchReason())
                    .matchedAt(entity.getMatchedAt())
                    .build();
        }

        // Use reconstitution factory method
        return TransactionRecord.reconstitute(
                TransactionId.of(entity.getId()),
                IdempotencyKey.of(entity.getIdempotencyKey()),
                entity.getExternalId(),
                entity.getType(),
                entity.getSource(),
                Money.of(entity.getAmount(), Currency.getInstance(entity.getCurrency())),
                entity.getTransactionDate(),
                entity.getDescription(),
                entity.getReferenceNumber(),
                entity.getStatus(),
                matchResult,
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getCreatedBy()
        );
    }

    default List<TransactionRecord> toDomainList(List<TransactionEntity> entities) {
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

    default String extractMatchedTransactionId(MatchResult matchResult) {
        return matchResult != null ? matchResult.getTargetTransactionId().getValue() : null;
    }

    default com.reconiq.domain.enums.MatchType extractMatchType(MatchResult matchResult) {
        return matchResult != null ? matchResult.getMatchType() : null;
    }

    default Double extractConfidenceScore(MatchResult matchResult) {
        return matchResult != null ? matchResult.getConfidenceScore() : null;
    }

    default String extractMatchReason(MatchResult matchResult) {
        return matchResult != null ? matchResult.getMatchReason() : null;
    }

    default java.time.LocalDateTime extractMatchedAt(MatchResult matchResult) {
        return matchResult != null ? matchResult.getMatchedAt() : null;
    }
}