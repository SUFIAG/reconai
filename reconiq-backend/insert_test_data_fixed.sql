-- =========================================
-- ReconIQ Test Data Population Script (Fixed)
-- =========================================

-- Clear existing test data
TRUNCATE TABLE reconciliation_exceptions CASCADE;
DELETE FROM transactions WHERE id LIKE 'test-%';
DELETE FROM reconciliation_jobs WHERE id LIKE 'job-%';

-- Insert test reconciliation jobs
INSERT INTO reconciliation_jobs (
    id, file_name, status, uploaded_by,
    total_records, processed_records, matched_records, unmatched_records, exceptions_count,
    started_at, completed_at, version
) VALUES
-- Completed job
(
    'job-completed-001',
    'bank_june_2026.csv',
    'COMPLETED',
    'admin@reconiq.com',
    1250,
    1250,
    1225,
    25,
    5,
    NOW() - INTERVAL '2 hours',
    NOW() - INTERVAL '1 hour 45 minutes',
    0
),
-- Processing job
(
    'job-processing-001',
    'gateway_q2_2026.csv',
    'PROCESSING',
    'admin@reconiq.com',
    2500,
    1625,
    1625,
    0,
    0,
    NOW() - INTERVAL '30 minutes',
    NULL,
    0
),
-- Failed job
(
    'job-failed-001',
    'payments_may_2026.csv',
    'FAILED',
    'admin@reconiq.com',
    3200,
    1120,
    1120,
    0,
    0,
    NOW() - INTERVAL '1 day',
    NOW() - INTERVAL '1 day' + INTERVAL '20 minutes',
    0
),
-- Pending job
(
    'job-pending-001',
    'supplier_june_2026.csv',
    'PENDING',
    'admin@reconiq.com',
    0,
    0,
    0,
    0,
    0,
    NOW() - INTERVAL '5 minutes',
    NULL,
    0
);

-- Insert matched transactions
INSERT INTO transactions (
    id, external_id, type, source, amount, currency,
    transaction_date, description, reference_number,
    status, match_confidence_score, matched_at,
    created_at, updated_at, created_by, idempotency_key, version
) VALUES
('test-txn-001', 'BANK-TXN-001', 'CREDIT', 'BANK_A', 15000.00, 'SAR',
 CURRENT_DATE - 1, 'Payment from Customer Alpha Corp', 'REF-10001',
 'MATCHED', 98.5, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-001', 0),

('test-txn-002', 'BANK-TXN-002', 'DEBIT', 'BANK_A', 8500.00, 'SAR',
 CURRENT_DATE - 2, 'Invoice Payment INV-2345', 'REF-10002',
 'MATCHED', 95.2, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-002', 0),

('test-txn-003', 'BANK-TXN-003', 'CREDIT', 'BANK_A', 22000.00, 'SAR',
 CURRENT_DATE - 3, 'Supplier Payment SUP-567', 'REF-10003',
 'MATCHED', 97.8, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-003', 0),

('test-txn-004', 'BANK-TXN-004', 'CREDIT', 'BANK_A', 12500.00, 'SAR',
 CURRENT_DATE - 4, 'Wire Transfer WT-1234', 'REF-10004',
 'MATCHED', 99.1, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-004', 0),

('test-txn-005', 'BANK-TXN-005', 'DEBIT', 'ERP_SYSTEM', 6700.00, 'SAR',
 CURRENT_DATE - 5, 'Payment to Vendor XYZ', 'REF-10005',
 'MATCHED', 96.5, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-005', 0),

('test-txn-006', 'BANK-TXN-006', 'CREDIT', 'BANK_A', 18900.00, 'SAR',
 CURRENT_DATE - 6, 'Customer Payment - ABC Ltd', 'REF-10006',
 'MATCHED', 98.2, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-006', 0),

('test-txn-007', 'BANK-TXN-007', 'DEBIT', 'ERP_SYSTEM', 9200.00, 'SAR',
 CURRENT_DATE - 7, 'Salary Payment - June 2026', 'REF-10007',
 'MATCHED', 97.3, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-007', 0),

('test-txn-008', 'BANK-TXN-008', 'CREDIT', 'BANK_A', 31000.00, 'SAR',
 CURRENT_DATE - 8, 'Large Customer Payment', 'REF-10008',
 'MATCHED', 99.5, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-008', 0),

('test-txn-009', 'BANK-TXN-009', 'DEBIT', 'BANK_A', 4500.00, 'SAR',
 CURRENT_DATE - 9, 'Utility Payment', 'REF-10009',
 'MATCHED', 94.8, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-009', 0),

('test-txn-010', 'BANK-TXN-010', 'CREDIT', 'ERP_SYSTEM', 27500.00, 'SAR',
 CURRENT_DATE - 10, 'Project Milestone Payment', 'REF-10010',
 'MATCHED', 98.9, NOW() - INTERVAL '1 hour 45 minutes',
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-010', 0);

-- Insert unmatched transactions
INSERT INTO transactions (
    id, external_id, type, source, amount, currency,
    transaction_date, description, reference_number,
    status, match_confidence_score, matched_at,
    created_at, updated_at, created_by, idempotency_key, version
) VALUES
('test-txn-u01', 'BANK-TXN-U01', 'CREDIT', 'BANK_A', 15500.00, 'SAR',
 CURRENT_DATE - 1, 'Unmatched - Amount Discrepancy', 'REF-10021',
 'UNMATCHED', NULL, NULL,
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-u01', 0),

('test-txn-u02', 'BANK-TXN-U02', 'DEBIT', 'BANK_A', 8500.00, 'SAR',
 CURRENT_DATE - 2, 'Unmatched - Missing in ERP', 'REF-10022',
 'UNMATCHED', NULL, NULL,
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-u02', 0),

('test-txn-u03', 'BANK-TXN-U03', 'CREDIT', 'BANK_A', 12300.00, 'SAR',
 CURRENT_DATE - 3, 'Unmatched - Reference Mismatch', 'REF-10023',
 'UNMATCHED', NULL, NULL,
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-u03', 0),

('test-txn-u04', 'BANK-TXN-U04', 'DEBIT', 'ERP_SYSTEM', 6750.00, 'SAR',
 CURRENT_DATE - 4, 'Unmatched - Date Issue', 'REF-10024',
 'UNMATCHED', NULL, NULL,
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-u04', 0),

('test-txn-u05', 'BANK-TXN-U05', 'CREDIT', 'BANK_A', 9800.00, 'SAR',
 CURRENT_DATE - 5, 'Unmatched - Duplicate Suspect', 'REF-10025',
 'UNMATCHED', NULL, NULL,
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '1 hour 45 minutes',
 'admin@reconiq.com', 'idem-test-txn-u05', 0);

-- Insert pending transactions (for processing job)
INSERT INTO transactions (
    id, external_id, type, source, amount, currency,
    transaction_date, description, reference_number,
    status, match_confidence_score, matched_at,
    created_at, updated_at, created_by, idempotency_key, version
) VALUES
('test-txn-p01', 'GW-TXN-001', 'CREDIT', 'GATEWAY', 5400.00, 'SAR',
 CURRENT_DATE - 1, 'Processing Payment Gateway Transaction', 'REF-20001',
 'PENDING', NULL, NULL,
 NOW() - INTERVAL '30 minutes', NOW(),
 'admin@reconiq.com', 'idem-test-txn-p01', 0),

('test-txn-p02', 'GW-TXN-002', 'DEBIT', 'ACCOUNTING', 3200.00, 'SAR',
 CURRENT_DATE - 2, 'Processing Accounting Entry', 'REF-20002',
 'PENDING', NULL, NULL,
 NOW() - INTERVAL '30 minutes', NOW(),
 'admin@reconiq.com', 'idem-test-txn-p02', 0),

('test-txn-p03', 'GW-TXN-003', 'CREDIT', 'GATEWAY', 7800.00, 'SAR',
 CURRENT_DATE - 3, 'Processing Online Payment', 'REF-20003',
 'MATCHED', 92.3, NOW(),
 NOW() - INTERVAL '30 minutes', NOW(),
 'admin@reconiq.com', 'idem-test-txn-p03', 0);

-- Insert reconciliation exceptions
INSERT INTO reconciliation_exceptions (
    id, job_id, transaction_id, exception_type, severity,
    source_value, target_value, difference_amount,
    description, status, resolution_notes,
    created_at, updated_at, resolved_at, resolved_by, version
) VALUES
('exc-001', 'job-completed-001', 'test-txn-u01',
 'AMOUNT_MISMATCH', 'CRITICAL',
 '15000.00', '15500.00', 500.00,
 'Transaction amount does not match between bank statement (SAR 15,000) and ERP system (SAR 15,500). Potential data entry error or missing fee.',
 'OPEN', NULL,
 NOW() - INTERVAL '1 hour 30 minutes', NOW() - INTERVAL '1 hour 30 minutes',
 NULL, NULL, 0),

('exc-002', 'job-completed-001', 'test-txn-u02',
 'MISSING_RECORD', 'HIGH',
 'REF-10022', 'N/A', 8500.00,
 'Record exists in bank statement (REF-10022, SAR 8,500) but not found in ERP system. Possible recording delay or missing posting.',
 'OPEN', NULL,
 NOW() - INTERVAL '1 hour 15 minutes', NOW() - INTERVAL '1 hour 15 minutes',
 NULL, NULL, 0),

('exc-003', 'job-completed-001', 'test-txn-001',
 'DATE_MISMATCH', 'MEDIUM',
 '2026-06-14', '2026-06-15', 0.00,
 'Transaction dates do not match. Bank: June 14, ERP: June 15. One-day difference due to cut-off time.',
 'RESOLVED',
 'Verified with accounting team. One-day difference is acceptable due to batch processing cutoff at 5 PM. Exception approved.',
 NOW() - INTERVAL '2 days', NOW() - INTERVAL '1 day',
 NOW() - INTERVAL '1 day', 'admin@reconiq.com', 0),

('exc-004', 'job-completed-001', 'test-txn-u05',
 'DUPLICATE', 'LOW',
 'REF-10025', 'REF-10025', 0.00,
 'Potential duplicate transaction found with same reference number REF-10025 appearing twice in source system.',
 'OPEN', NULL,
 NOW() - INTERVAL '50 minutes', NOW() - INTERVAL '50 minutes',
 NULL, NULL, 0),

('exc-005', 'job-completed-001', 'test-txn-u03',
 'REFERENCE_MISMATCH', 'MEDIUM',
 'REF-10023', 'REF-10024', 0.00,
 'Reference number mismatch. Source: REF-10023, Target: REF-10024. Numbers are very similar, possible typo.',
 'OPEN', NULL,
 NOW() - INTERVAL '40 minutes', NOW() - INTERVAL '40 minutes',
 NULL, NULL, 0);

-- Insert audit log entries
INSERT INTO audit_log (
    audit_id, entity_type, entity_id, action, user_id,
    timestamp, ip_address, metadata
) VALUES
('audit-001', 'RECONCILIATION_JOB', 'job-completed-001', 'COMPLETED', 'admin@reconiq.com',
 NOW() - INTERVAL '1 hour 45 minutes', '127.0.0.1',
 '{"matchRate": 98, "message": "Reconciliation job completed successfully"}'::jsonb),

('audit-002', 'EXCEPTION', 'exc-003', 'RESOLVED', 'admin@reconiq.com',
 NOW() - INTERVAL '1 day', '127.0.0.1',
 '{"reason": "Date mismatch exception resolved - approved by accounting team"}'::jsonb),

('audit-003', 'FILE_UPLOAD', 'job-completed-001', 'UPLOADED', 'admin@reconiq.com',
 NOW() - INTERVAL '2 hours', '127.0.0.1',
 '{"fileName": "bank_june_2026.csv", "recordCount": 1250}'::jsonb),

('audit-004', 'RECONCILIATION_JOB', 'job-completed-001', 'STARTED', 'admin@reconiq.com',
 NOW() - INTERVAL '2 hours', '127.0.0.1',
 '{"jobName": "June 2026 Bank Reconciliation"}'::jsonb);

-- Verify data
SELECT '=== Data Population Summary ===' AS info;
SELECT 'Reconciliation Jobs' AS entity, COUNT(*) AS count FROM reconciliation_jobs
UNION ALL
SELECT 'Transactions', COUNT(*) FROM transactions
UNION ALL
SELECT 'Exceptions', COUNT(*) FROM reconciliation_exceptions
UNION ALL
SELECT 'Audit Logs', COUNT(*) FROM audit_log;

SELECT '';
SELECT '=== Status Breakdown ===' AS info;
SELECT 'Jobs by Status:' AS category, status, COUNT(*) AS count
FROM reconciliation_jobs
GROUP BY status;

SELECT '';
SELECT 'Transactions by Status:' AS category, status::TEXT, COUNT(*) AS count
FROM transactions
GROUP BY status;

SELECT '';
SELECT 'Exceptions by Status:' AS category, status, COUNT(*) AS count
FROM reconciliation_exceptions
GROUP BY status;

