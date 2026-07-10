package com.reconiq.adapters.output.persistence.adapter;

import com.reconiq.adapters.output.persistence.entity.ReconciliationExceptionEntity;
import com.reconiq.adapters.output.persistence.mapper.ReconciliationExceptionPersistenceMapper;
import com.reconiq.adapters.output.persistence.repository.JpaReconciliationExceptionRepository;
import com.reconiq.domain.enums.ExceptionSeverity;
import com.reconiq.domain.enums.ExceptionStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationException;
import com.reconiq.domain.valueobject.ExceptionId;
import com.reconiq.domain.valueobject.TransactionId;
import com.reconiq.ports.output.ReconciliationExceptionRepositoryPort;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Reconciliation Exception Repository Adapter
 * FIXED: Added all missing methods and proper entity merge handling
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReconciliationExceptionRepositoryAdapter implements ReconciliationExceptionRepositoryPort {

    private final JpaReconciliationExceptionRepository jpaRepository;
    private final ReconciliationExceptionPersistenceMapper mapper;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public ReconciliationException save(ReconciliationException exception) {
        log.debug("Saving reconciliation exception: {}", exception.getId().getValue());
        
        // Check if entity already exists in database
        Optional<ReconciliationExceptionEntity> existingEntity = 
            jpaRepository.findById(exception.getId().getValue());
        
        ReconciliationExceptionEntity entity;
        if (existingEntity.isPresent()) {
            // Update existing entity to avoid Hibernate session conflict
            entity = existingEntity.get();
            updateEntityFromDomain(entity, exception);
        } else {
            // Create new entity
            entity = mapper.toEntity(exception);
        }
        
        ReconciliationExceptionEntity saved = jpaRepository.save(entity);
        entityManager.flush(); // Ensure changes are persisted
        return mapper.toDomain(saved);
    }
    
    /**
     * Update existing entity with domain model values
     */
    private void updateEntityFromDomain(ReconciliationExceptionEntity entity, ReconciliationException domain) {
        entity.setStatus(domain.getStatus());
        entity.setSeverity(domain.getSeverity());
        entity.setAssignedTo(domain.getAssignedTo());
        entity.setResolutionNotes(domain.getResolutionNotes());
        entity.setResolvedAt(domain.getResolvedAt());
        
        // Update AI explanation if present
        if (domain.getAiExplanation() != null) {
            entity.setAiCause(domain.getAiExplanation().getCause());
            entity.setAiExplanation(domain.getAiExplanation().getExplanation());
            entity.setAiSuggestedAction(domain.getAiExplanation().getSuggestedAction());
            entity.setAiConfidence(domain.getAiExplanation().getConfidence());
            entity.setAiGeneratedAt(domain.getAiExplanation().getGeneratedAt());
        }
    }

    @Override
    public Optional<ReconciliationException> findById(ExceptionId id) {
        return jpaRepository.findById(id.getValue())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<ReconciliationException> findByTransactionId(TransactionId transactionId) {
        return jpaRepository.findByTransactionId(transactionId.getValue())
                .map(mapper::toDomain);
    }

    @Override
    public List<ReconciliationException> findByStatus(ExceptionStatus status) {
        List<ReconciliationExceptionEntity> entities = jpaRepository.findByStatus(status);
        return mapper.toDomainList(entities);
    }

    @Override
    public List<ReconciliationException> findBySeverity(ExceptionSeverity severity) {
        List<ReconciliationExceptionEntity> entities = jpaRepository.findBySeverity(severity);
        return mapper.toDomainList(entities);
    }

    @Override
    public List<ReconciliationException> findByAssignedTo(String userId) {
        List<ReconciliationExceptionEntity> entities = jpaRepository.findByAssignedTo(userId);
        return mapper.toDomainList(entities);
    }

    @Override
    public List<ReconciliationException> findOpen() {
        List<ReconciliationExceptionEntity> entities = jpaRepository.findOpen();
        return mapper.toDomainList(entities);
    }

    @Override
    public List<ReconciliationException> findCritical() {
        List<ReconciliationExceptionEntity> entities = jpaRepository.findBySeverity(ExceptionSeverity.CRITICAL);
        return mapper.toDomainList(entities);
    }

    @Override
    public long countByStatus(ExceptionStatus status) {
        return jpaRepository.countByStatus(status);
    }

    @Override
    public long countBySeverity(ExceptionSeverity severity) {
        return jpaRepository.countBySeverity(severity);
    }

    @Override
    public long countAll() {
        return jpaRepository.count();
    }

    @Override
    public BigDecimal calculateTotalFinancialImpact() {
        return jpaRepository.calculateTotalFinancialImpact();
    }

    @Override
    public List<ReconciliationExceptionRepositoryPort.ExceptionStatDTO> getTopExceptionsByType(int limit) {
        return jpaRepository.getTopExceptionsByType(limit);
    }
}