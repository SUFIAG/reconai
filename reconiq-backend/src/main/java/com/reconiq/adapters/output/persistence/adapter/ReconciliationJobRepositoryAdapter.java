package com.reconiq.adapters.output.persistence.adapter;

import com.reconiq.adapters.output.persistence.entity.ReconciliationJobEntity;
import com.reconiq.adapters.output.persistence.mapper.ReconciliationJobPersistenceMapper;
import com.reconiq.adapters.output.persistence.repository.JpaReconciliationJobRepository;
import com.reconiq.domain.enums.ReconciliationJobStatus;
import com.reconiq.domain.model.reconciliation.ReconciliationJob;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.ReconciliationJobId;
import com.reconiq.ports.output.ReconciliationJobRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * PHASE 5: Reconciliation Job Repository Adapter
 * Enhanced with idempotency support
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReconciliationJobRepositoryAdapter implements ReconciliationJobRepositoryPort {

    private final JpaReconciliationJobRepository jpaRepository;
    private final ReconciliationJobPersistenceMapper mapper;

    @Override
    @Transactional
    public ReconciliationJob save(ReconciliationJob job) {
        log.debug("Saving reconciliation job: {}", job.getId().getValue());
        ReconciliationJobEntity entity = mapper.toEntity(job);
        ReconciliationJobEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReconciliationJob> findById(ReconciliationJobId id) {
        return jpaRepository.findById(id.getValue())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ReconciliationJob> findByIdempotencyKey(IdempotencyKey key) {
        return jpaRepository.findByIdempotencyKey(key.getValue())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReconciliationJob> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReconciliationJob> findByStatus(ReconciliationJobStatus status) {
        return jpaRepository.findByStatus(status).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReconciliationJob> findByStatus(ReconciliationJobStatus status, Pageable pageable) {
        return jpaRepository.findByStatus(status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReconciliationJob> findByUploadedBy(String uploadedBy) {
        return jpaRepository.findByUploadedBy(uploadedBy).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReconciliationJob> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return jpaRepository.findByStartedAtBetween(startDate, endDate).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(ReconciliationJobStatus status) {
        return jpaRepository.countByStatus(status);
    }

    @Override
    @Transactional
    public void deleteById(ReconciliationJobId id) {
        log.debug("Deleting reconciliation job: {}", id.getValue());
        jpaRepository.deleteById(id.getValue());
    }

    @Override
    @Transactional(readOnly = true)
    public long countAll() {
        return jpaRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReconciliationJob> findRecent(int limit) {
        return jpaRepository.findTopByOrderByStartedAtDesc(org.springframework.data.domain.PageRequest.of(0, limit))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}