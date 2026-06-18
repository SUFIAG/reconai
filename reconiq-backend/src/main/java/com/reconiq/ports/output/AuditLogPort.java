package com.reconiq.ports.output;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Output Port: Audit Logging
 * Immutable audit trail for compliance
 */
public interface AuditLogPort {

    /**
     * Log audit entry
     * MUST be append-only (immutable)
     */
    void log(AuditEntry entry);

    /**
     * Query audit log (for investigations)
     */
    List<AuditEntry> findByEntity(String entityType, String entityId);

    List<AuditEntry> findByUser(String userId, LocalDateTime from, LocalDateTime to);

    List<AuditEntry> findByAction(String action, LocalDateTime from, LocalDateTime to);

    /**
     * Audit entry record - immutable
     */
    record AuditEntry(
            String auditId,              // Unique audit entry ID
            String entityType,           // Transaction, Job, Exception
            String entityId,             // Entity identifier
            String action,               // CREATED, UPDATED, MATCHED, RESOLVED
            String userId,               // Who performed the action
            String ipAddress,            // Source IP (for security)
            Map<String, Object> before,  // State before change
            Map<String, Object> after,   // State after change
            Map<String, Object> metadata,// Additional context
            LocalDateTime timestamp
    ) {
        public AuditEntry {
            if (auditId == null) throw new IllegalArgumentException("Audit ID required");
            if (entityType == null) throw new IllegalArgumentException("Entity type required");
            if (action == null) throw new IllegalArgumentException("Action required");
            if (timestamp == null) timestamp = LocalDateTime.now();
        }
    }
}