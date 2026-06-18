-- V2__add_optimistic_locking.sql
-- Add version columns for optimistic locking to prevent lost updates

-- Add version column to transactions table
ALTER TABLE transactions
ADD COLUMN version BIGINT DEFAULT 0;

-- Add version column to reconciliation_jobs table
ALTER TABLE reconciliation_jobs
ADD COLUMN version BIGINT DEFAULT 0;

-- Add version column to reconciliation_exceptions table
ALTER TABLE reconciliation_exceptions
ADD COLUMN version BIGINT DEFAULT 0;

-- Update existing records to have version = 0
UPDATE transactions SET version = 0 WHERE version IS NULL;
UPDATE reconciliation_jobs SET version = 0 WHERE version IS NULL;
UPDATE reconciliation_exceptions SET version = 0 WHERE version IS NULL;

-- Make version columns NOT NULL after setting defaults
ALTER TABLE transactions ALTER COLUMN version SET NOT NULL;
ALTER TABLE reconciliation_jobs ALTER COLUMN version SET NOT NULL;
ALTER TABLE reconciliation_exceptions ALTER COLUMN version SET NOT NULL;

