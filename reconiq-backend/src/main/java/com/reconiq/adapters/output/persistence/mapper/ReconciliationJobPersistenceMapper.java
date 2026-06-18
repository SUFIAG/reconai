package com.reconiq.adapters.output.persistence.mapper;

import com.reconiq.adapters.output.persistence.entity.ReconciliationJobEntity;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import org.mapstruct.*;

/**
 * Reconciliation Job Persistence Mapper using MapStruct
 *
 * FIXED: Removed invalid target="." mapping
 */
@Mapper(componentModel = "spring")
public interface ReconciliationJobPersistenceMapper {

    @Mapping(target = "id", expression = "java(domain.getId().getValue())")
    @Mapping(target = "idempotencyKey", ignore = true)
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "uploadedBy", source = "uploadedBy")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "totalRecords", source = "totalRecords")
    @Mapping(target = "processedRecords", source = "processedRecords")
    @Mapping(target = "matchedRecords", source = "matchedRecords")
    @Mapping(target = "unmatchedRecords", source = "unmatchedRecords")
    @Mapping(target = "exceptionsCount", source = "exceptionsCount")
    @Mapping(target = "errorMessage", source = "errorMessage")
    @Mapping(target = "startedAt", source = "startedAt")
    @Mapping(target = "completedAt", source = "completedAt")
    @Mapping(target = "version", ignore = true)
    ReconciliationJobEntity toEntity(ReconciliationJob domain);

    /**
     * Reconstitute domain model from JPA entity
     * Uses custom default method
     */
    default ReconciliationJob toDomain(ReconciliationJobEntity entity) {
        if (entity == null) {
            return null;
        }

        return ReconciliationJob.reconstitute(
                ReconciliationJobId.of(entity.getId()),
                entity.getFileName(),
                entity.getUploadedBy(),
                entity.getStatus(),
                entity.getTotalRecords(),
                entity.getProcessedRecords(),
                entity.getMatchedRecords(),
                entity.getUnmatchedRecords(),
                entity.getExceptionsCount(),
                entity.getErrorMessage(),
                entity.getStartedAt(),
                entity.getCompletedAt()
        );
    }
}