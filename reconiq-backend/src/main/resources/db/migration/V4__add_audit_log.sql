-- V4: Add Audit Log Table
-- Purpose: Immutable audit trail for compliance and security

CREATE TABLE audit_log (
    audit_id VARCHAR(36) PRIMARY KEY,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    action VARCHAR(100) NOT NULL,
    user_id VARCHAR(100),
    ip_address VARCHAR(45),
    before_state JSONB,
    after_state JSONB,
    metadata JSONB,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for efficient querying
CREATE INDEX idx_audit_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_user ON audit_log(user_id, timestamp);
CREATE INDEX idx_audit_action ON audit_log(action, timestamp);
CREATE INDEX idx_audit_timestamp ON audit_log(timestamp);

-- Comment
COMMENT ON TABLE audit_log IS 'Immutable audit trail for all system changes';
COMMENT ON COLUMN audit_log.audit_id IS 'Unique identifier for audit entry';
COMMENT ON COLUMN audit_log.entity_type IS 'Type of entity being audited (e.g., USER, JOB)';
COMMENT ON COLUMN audit_log.entity_id IS 'ID of the entity being audited';
COMMENT ON COLUMN audit_log.action IS 'Action performed (e.g., CREATE, UPDATE, DELETE)';
COMMENT ON COLUMN audit_log.user_id IS 'ID of user who performed the action';
COMMENT ON COLUMN audit_log.ip_address IS 'IP address of the requester';
COMMENT ON COLUMN audit_log.before_state IS 'State of entity before change (JSON)';
COMMENT ON COLUMN audit_log.after_state IS 'State of entity after change (JSON)';
COMMENT ON COLUMN audit_log.metadata IS 'Additional metadata about the action (JSON)';
COMMENT ON COLUMN audit_log.timestamp IS 'When the action occurred';

