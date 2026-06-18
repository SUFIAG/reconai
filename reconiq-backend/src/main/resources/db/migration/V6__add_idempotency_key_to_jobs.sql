-- Add idempotency_key column to reconciliation_jobs table
ALTER TABLE reconciliation_jobs
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(255) UNIQUE;

-- Create index for idempotency_key
CREATE INDEX IF NOT EXISTS idx_job_idempotency_key ON reconciliation_jobs(idempotency_key);

-- Add idempotency_key column to transactions table (with default for existing rows)
ALTER TABLE transactions
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(255);

-- Set unique constraint on idempotency_key for transactions
ALTER TABLE transactions
    ADD CONSTRAINT uk_transaction_idempotency_key UNIQUE (idempotency_key);

-- Create index for transaction idempotency_key
CREATE INDEX IF NOT EXISTS idx_transaction_idempotency_key ON transactions(idempotency_key);

