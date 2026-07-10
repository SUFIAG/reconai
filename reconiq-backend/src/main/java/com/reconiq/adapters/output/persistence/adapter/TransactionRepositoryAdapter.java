package com.reconiq.adapters.output.persistence.adapter;

import com.reconiq.adapters.output.persistence.entity.TransactionEntity;
import com.reconiq.adapters.output.persistence.mapper.TransactionPersistenceMapper;
import com.reconiq.adapters.output.persistence.repository.JpaTransactionRepository;
import com.reconiq.domain.enums.TransactionStatus;
import com.reconiq.domain.model.transaction.TransactionRecord;
import com.reconiq.domain.valueobject.IdempotencyKey;
import com.reconiq.domain.valueobject.TransactionId;
import com.reconiq.ports.output.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * PHASE 5: Transaction Repository Adapter
 * Implements hexagonal port with full batch processing support
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionRepositoryAdapter implements TransactionRepositoryPort {

    private final JpaTransactionRepository jpaRepository;
    private final TransactionPersistenceMapper mapper;

    @Override
    @Transactional
    public TransactionRecord save(TransactionRecord transaction) {
        log.debug("Saving transaction: {}", transaction.getId().getValue());
        TransactionEntity entity = mapper.toEntity(transaction);
        TransactionEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    @Transactional
    public void saveAll(List<TransactionRecord> transactions) {
        log.debug("Batch saving {} transactions", transactions.size());
        List<TransactionEntity> entities = transactions.stream()
                .map(mapper::toEntity)
                .toList();
        jpaRepository.saveAll(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public Stream<TransactionRecord> streamAll() {
        log.debug("Streaming all transactions");
        return jpaRepository.streamAll()
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Stream<TransactionRecord> streamByStatus(TransactionStatus status) {
        log.debug("Streaming transactions by status: {}", status);
        return jpaRepository.streamByStatus(status)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionRecord> findById(TransactionId id) {
        return jpaRepository.findById(id.getValue())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionRecord> findAll(Pageable pageable) {
        log.debug("Finding all transactions with pagination");
        return jpaRepository.findAll(pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionRecord> findByIdempotencyKey(IdempotencyKey key) {
        return jpaRepository.findByIdempotencyKey(key.getValue())
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TransactionRecord> findByExternalId(String externalId) {
        return jpaRepository.findByExternalId(externalId)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionRecord> findByStatus(TransactionStatus status, Pageable pageable) {
        return jpaRepository.findByStatus(status, pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionRecord> findByDateRange(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        return jpaRepository.findByDateRange(startDate, endDate, pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> findUnmatched(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return jpaRepository.findUnmatched(pageable).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> findAllUnmatched() {
        log.debug("Finding all unmatched transactions");
        return jpaRepository.findAllUnmatched().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> findUnmatchedBySource(String source) {
        log.debug("Finding unmatched transactions for source: {}", source);
        return jpaRepository.findUnmatchedBySource(source).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionRecord> findCandidatesForMatching(
            String targetSource,
            LocalDate startDate,
            LocalDate endDate
    ) {
        log.debug("Finding candidate transactions: source={}, dateRange={} to {}",
                  targetSource, startDate, endDate);
        return jpaRepository.findCandidatesForMatching(targetSource, startDate, endDate)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionRecord> findUnmatched(Pageable pageable) {
        List<TransactionStatus> unmatchedStatuses = List.of(
                TransactionStatus.PENDING,
                TransactionStatus.UNMATCHED
        );
        return jpaRepository.findByStatusIn(unmatchedStatuses, pageable)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(TransactionStatus status) {
        return jpaRepository.countByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByExternalId(String externalId) {
        return jpaRepository.existsByExternalId(externalId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Boolean> existsByExternalIds(List<String> externalIds) {
        return jpaRepository.existsByExternalIds(externalIds).stream()
                .collect(Collectors.toMap(
                        JpaTransactionRepository.ExternalIdExistsProjection::getExternalId,
                        JpaTransactionRepository.ExternalIdExistsProjection::getExists
                ));
    }
}