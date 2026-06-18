package com.reconiq.adapters.output.persistence.adapter;

import com.reconiq.adapters.output.persistence.entity.AuditEntity;
import com.reconiq.adapters.output.persistence.repository.JpaAuditRepository;
import com.reconiq.ports.output.AuditLogPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * PHASE 5: Audit Log Adapter
 * Implements immutable audit trail for compliance
 *
 * CRITICAL: Uses REQUIRES_NEW to ensure audit logs
 * are persisted even if main transaction rolls back
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogAdapter implements AuditLogPort {

    private final JpaAuditRepository jpaAuditRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(AuditEntry entry) {
        log.debug("Logging audit entry: {} - {}", entry.entityType(), entry.action());

        try {
            AuditEntity entity = toEntity(entry);
            jpaAuditRepository.save(entity);

        } catch (Exception e) {
            // Critical: audit logging should never fail the main transaction
            log.error("Failed to log audit entry (non-fatal): {} - {}",
                    entry.entityType(), entry.action(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEntry> findByEntity(String entityType, String entityId) {
        return jpaAuditRepository.findByEntityTypeAndEntityIdOrderByTimestampDesc(entityType, entityId)
                .stream()
                .map(this::toAuditEntry)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEntry> findByUser(String userId, LocalDateTime from, LocalDateTime to) {
        return jpaAuditRepository.findByUserIdAndTimestampBetween(userId, from, to)
                .stream()
                .map(this::toAuditEntry)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditEntry> findByAction(String action, LocalDateTime from, LocalDateTime to) {
        return jpaAuditRepository.findByActionAndTimestampBetween(action, from, to)
                .stream()
                .map(this::toAuditEntry)
                .collect(Collectors.toList());
    }

    // ============================================
    // MAPPING METHODS
    // ============================================

    private AuditEntity toEntity(AuditEntry entry) {
        return AuditEntity.builder()
                .auditId(entry.auditId())
                .entityType(entry.entityType())
                .entityId(entry.entityId())
                .action(entry.action())
                .userId(entry.userId())
                .ipAddress(entry.ipAddress())
                .beforeState(entry.before())
                .afterState(entry.after())
                .metadata(entry.metadata())
                .timestamp(entry.timestamp())
                .build();
    }

    private AuditEntry toAuditEntry(AuditEntity entity) {
        return new AuditEntry(
                entity.getAuditId(),
                entity.getEntityType(),
                entity.getEntityId(),
                entity.getAction(),
                entity.getUserId(),
                entity.getIpAddress(),
                entity.getBeforeState(),
                entity.getAfterState(),
                entity.getMetadata(),
                entity.getTimestamp()
        );
    }
}