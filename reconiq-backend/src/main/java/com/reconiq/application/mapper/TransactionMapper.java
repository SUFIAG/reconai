package com.reconiq.application.mapper;

import com.reconiq.application.dto.TransactionDTO;
import com.reconiq.application.dto.TransactionImportDTO;
import com.reconiq.domain.enums.TransactionSource;
import com.reconiq.domain.enums.TransactionType;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.Money;
import org.mapstruct.*;

import java.util.Currency;

/**
 * Transaction Mapper using MapStruct
 * Application Layer - Domain <-> DTO
 */
@Mapper(componentModel = "spring")
public interface TransactionMapper {

    /**
     * Map CSV import DTO to domain model
     * Uses Builder pattern for complex object creation
     */
    default TransactionRecord toDomain(TransactionImportDTO dto, String createdBy) {
        if (dto == null) {
            return null;
        }

        return TransactionRecord.builder()
                .idempotencyKey(IdempotencyKey.generate())
                .externalId(dto.externalId())
                .type(TransactionType.valueOf(dto.type().toUpperCase()))
                .source(TransactionSource.valueOf(dto.source().toUpperCase()))
                .amount(Money.of(dto.amount(), Currency.getInstance(dto.currency())))
                .transactionDate(dto.transactionDate())
                .description(dto.description())
                .referenceNumber(dto.referenceNumber())
                .createdBy(createdBy)
                .build();
    }

    /**
     * Map domain model to DTO (for API responses)
     */
    @Mapping(target = "id", expression = "java(transaction.getId().getValue())")
    @Mapping(target = "externalId", source = "externalId")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "source", source = "source")
    @Mapping(target = "amount", expression = "java(transaction.getAmount().getAmount())")
    @Mapping(target = "currency", expression = "java(transaction.getAmount().getCurrencyCode())")
    @Mapping(target = "transactionDate", source = "transactionDate")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "referenceNumber", source = "referenceNumber")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "updatedAt", source = "updatedAt")
    TransactionDTO toDTO(TransactionRecord transaction);
}