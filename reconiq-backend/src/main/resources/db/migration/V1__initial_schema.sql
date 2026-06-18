-- V1__initial_schema.sql
-- Initial database schema for ReconIQ

-- ============================================
-- TRANSACTIONS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS transactions (
                                            id VARCHAR(36) PRIMARY KEY,
    external_id VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    source VARCHAR(100) NOT NULL,
    amount NUMERIC(19, 4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    transaction_date DATE NOT NULL,
    description TEXT,
    reference_number VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_transactions_external_id UNIQUE(external_id)
    );

CREATE INDEX idx_transactions_status ON transactions(status);
CREATE INDEX idx_transactions_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_external_id ON transactions(external_id);

-- ============================================
-- RECONCILIATION JOBS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS reconciliation_jobs (
                                                   id VARCHAR(36) PRIMARY KEY,
    file_name VARCHAR(500) NOT NULL,
    uploaded_by VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    total_records INTEGER DEFAULT 0,
    processed_records INTEGER DEFAULT 0,
    matched_records INTEGER DEFAULT 0,
    unmatched_records INTEGER DEFAULT 0,
    exceptions_count INTEGER DEFAULT 0,
    error_message TEXT,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
    );

CREATE INDEX idx_reconciliation_jobs_status ON reconciliation_jobs(status);
CREATE INDEX idx_reconciliation_jobs_uploaded_by ON reconciliation_jobs(uploaded_by);
CREATE INDEX idx_reconciliation_jobs_started_at ON reconciliation_jobs(started_at DESC);

-- ============================================
-- MATCH RESULTS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS match_results (
                                             id VARCHAR(36) PRIMARY KEY,
    source_transaction_id VARCHAR(36) NOT NULL,
    target_transaction_id VARCHAR(36) NOT NULL,
    match_type VARCHAR(50) NOT NULL,
    confidence_score NUMERIC(5, 4) NOT NULL,
    amount_difference NUMERIC(19, 4),
    amount_difference_currency VARCHAR(3),
    date_difference_days INTEGER,
    match_reason TEXT,
    matched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_match_source FOREIGN KEY (source_transaction_id)
    REFERENCES transactions(id) ON DELETE CASCADE,
    CONSTRAINT fk_match_target FOREIGN KEY (target_transaction_id)
    REFERENCES transactions(id) ON DELETE CASCADE
    );

CREATE INDEX idx_match_results_source ON match_results(source_transaction_id);
CREATE INDEX idx_match_results_target ON match_results(target_transaction_id);

-- ============================================
-- RECONCILIATION EXCEPTIONS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS reconciliation_exceptions (
                                                         id VARCHAR(36) PRIMARY KEY,
    transaction_id VARCHAR(36) NOT NULL,
    type VARCHAR(100) NOT NULL,
    severity VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    financial_impact NUMERIC(19, 4),
    financial_impact_currency VARCHAR(3),
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    assigned_to VARCHAR(255),
    resolution_notes TEXT,
    detected_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,

    CONSTRAINT fk_exception_transaction FOREIGN KEY (transaction_id)
    REFERENCES transactions(id) ON DELETE CASCADE
    );

CREATE INDEX idx_exceptions_status ON reconciliation_exceptions(status);
CREATE INDEX idx_exceptions_severity ON reconciliation_exceptions(severity);
CREATE INDEX idx_exceptions_transaction_id ON reconciliation_exceptions(transaction_id);
CREATE INDEX idx_exceptions_assigned_to ON reconciliation_exceptions(assigned_to);

-- ============================================
-- AI EXPLANATIONS TABLE
-- ============================================
CREATE TABLE IF NOT EXISTS ai_explanations (
                                               id VARCHAR(36) PRIMARY KEY,
    exception_id VARCHAR(36) NOT NULL,
    cause TEXT,
    explanation TEXT NOT NULL,
    suggested_action TEXT,
    confidence NUMERIC(5, 4) NOT NULL,
    raw_response TEXT,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_ai_explanation_exception FOREIGN KEY (exception_id)
    REFERENCES reconciliation_exceptions(id) ON DELETE CASCADE
    );

CREATE INDEX idx_ai_explanations_exception_id ON ai_explanations(exception_id);

-- ============================================
-- AUDIT LOG TABLE (for future use)
-- ============================================
CREATE TABLE IF NOT EXISTS audit_logs (
                                          id VARCHAR(36) PRIMARY KEY,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(36) NOT NULL,
    action VARCHAR(50) NOT NULL,
    user_id VARCHAR(255),
    details JSONB,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_timestamp ON audit_logs(timestamp DESC);
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);

-- ============================================
-- COMMENTS
-- ============================================
COMMENT ON TABLE transactions IS 'Stores all financial transaction records from various sources';
COMMENT ON TABLE reconciliation_jobs IS 'Tracks reconciliation job execution and progress';
COMMENT ON TABLE match_results IS 'Stores matching results between transaction pairs';
COMMENT ON TABLE reconciliation_exceptions IS 'Tracks exceptions and discrepancies found during reconciliation';
COMMENT ON TABLE ai_explanations IS 'Stores AI-generated explanations for exceptions';
COMMENT ON TABLE audit_logs IS 'Audit trail for all significant actions in the system';