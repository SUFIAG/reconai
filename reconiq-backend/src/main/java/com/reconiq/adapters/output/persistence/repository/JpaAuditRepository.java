package com.reconiq.adapters.output.persistence.repository;

import com.reconiq.adapters.output.persistence.entity.AuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * PHASE 5: JPA Audit Repository
 */
@Repository
public interface JpaAuditRepository extends JpaRepository<AuditEntity, String> {

    List<AuditEntity> findByEntityTypeAndEntityIdOrderByTimestampDesc(
            String entityType,
            String entityId
    );

    List<AuditEntity> findByUserIdAndTimestampBetween(
            String userId,
            LocalDateTime from,
            LocalDateTime to
    );

    List<AuditEntity> findByActionAndTimestampBetween(
            String action,
            LocalDateTime from,
            LocalDateTime to
    );

    List<AuditEntity> findByTimestampBefore(LocalDateTime before);
}