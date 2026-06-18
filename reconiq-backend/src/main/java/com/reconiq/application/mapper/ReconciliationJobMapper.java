package com.reconiq.application.mapper;

import com.reconiq.application.dto.ReconciliationJobDTO;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import org.mapstruct.*;

/**
 * Reconciliation Job Mapper using MapStruct
 */
@Mapper(componentModel = "spring")
public interface ReconciliationJobMapper {

    @Mapping(target = "id", expression = "java(job.getId().getValue())")
    @Mapping(target = "fileName", source = "fileName")
    @Mapping(target = "uploadedBy", source = "uploadedBy")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "totalRecords", source = "totalRecords")
    @Mapping(target = "processedRecords", source = "processedRecords")
    @Mapping(target = "matchedRecords", source = "matchedRecords")
    @Mapping(target = "unmatchedRecords", source = "unmatchedRecords")
    @Mapping(target = "exceptionsCount", source = "exceptionsCount")
    @Mapping(target = "matchRate", expression = "java(job.getMatchRate())")
    @Mapping(target = "exceptionRate", expression = "java(job.getExceptionRate())")
    @Mapping(target = "progressPercentage", expression = "java(job.getProgressPercentage())")
    @Mapping(target = "errorMessage", source = "errorMessage")
    @Mapping(target = "startedAt", source = "startedAt")
    @Mapping(target = "completedAt", source = "completedAt")
    ReconciliationJobDTO toDTO(ReconciliationJob job);
}