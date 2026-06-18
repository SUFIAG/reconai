-- V5: Add AI columns to reconciliation_exceptions table
-- Purpose: Add AI-generated analysis fields directly to exceptions table

ALTER TABLE reconciliation_exceptions
    ADD COLUMN IF NOT EXISTS ai_cause VARCHAR(500),
ADD COLUMN IF NOT EXISTS ai_explanation VARCHAR(2000),
ADD COLUMN IF NOT EXISTS ai_suggested_action VARCHAR(1000),
ADD COLUMN IF NOT EXISTS ai_confidence DOUBLE PRECISION,
ADD COLUMN IF NOT EXISTS ai_generated_at TIMESTAMP;

-- Comments
COMMENT ON COLUMN reconciliation_exceptions.ai_cause IS 'AI-identified root cause of the exception';
COMMENT ON COLUMN reconciliation_exceptions.ai_explanation IS 'AI-generated detailed explanation';
COMMENT ON COLUMN reconciliation_exceptions.ai_suggested_action IS 'AI-suggested action to resolve the exception';
COMMENT ON COLUMN reconciliation_exceptions.ai_confidence IS 'Confidence score of AI analysis (0.0 to 1.0)';
COMMENT ON COLUMN reconciliation_exceptions.ai_generated_at IS 'Timestamp when AI analysis was generated';

