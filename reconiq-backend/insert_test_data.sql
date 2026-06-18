-- =========================================
-- ReconIQ Test Data Population Script
-- =========================================

-- Clear existing data (except admin user)
DELETE FROM audit_log WHERE id != '';
DELETE FROM reconciliation_exceptions WHERE id != '';
DELETE FROM transactions WHERE id != '';
DELETE FROM reconciliation_jobs WHERE id != '';

-- Insert test reconciliation jobs
INSERT INTO reconciliation_jobs (
    id, job_name, job_type, source_file_path, target_file_path,
    status, uploaded_by, total_records, matched_records, unmatched_records,
    progress_percentage, started_at, completed_at, created_at, updated_at, version
) VALUES
-- Completed job
(
    gen_random_uuid(),
    'June 2026 Bank Reconciliation',
    'BANK_STATEMENT',
    '/uploads/bank_june_2026.csv',
    '/uploads/erp_june_2026.csv',
    'COMPLETED',
    (SELECT id FROM users WHERE email = 'admin@reconiq.com'),
    1250,
    1225,
    25,
    100,
    NOW() - INTERVAL '2 hours',
    NOW() - INTERVAL '1 hour 45 minutes',
    NOW() - INTERVAL '2 hours',
    NOW() - INTERVAL '1 hour 45 minutes',
    0
),
-- Processing job
(
    gen_random_uuid(),
    'Q2 Payment Gateway Reconciliation',
    'PAYMENT_GATEWAY',
    '/uploads/gateway_q2_2026.csv',
    '/uploads/accounting_q2_2026.csv',
    'PROCESSING',
    (SELECT id FROM users WHERE email = 'admin@reconiq.com'),
    2500,
    1625,
    0,
    65,
    NOW() - INTERVAL '30 minutes',
    NULL,
    NOW() - INTERVAL '30 minutes',
    NOW(),
    0
),
-- Failed job
(
    gen_random_uuid(),
    'May Payment Records',
    'INVOICE',
    '/uploads/payments_may_2026.csv',
    '/uploads/invoices_may_2026.csv',
    'FAILED',
    (SELECT id FROM users WHERE email = 'admin@reconiq.com'),
    3200,
    1120,
    0,
    35,
    NOW() - INTERVAL '1 day',
    NOW() - INTERVAL '1 day' + INTERVAL '20 minutes',
    NOW() - INTERVAL '1 day',
    NOW() - INTERVAL '1 day' + INTERVAL '20 minutes',
    0
),
-- Pending job
(
    gen_random_uuid(),
    'Supplier Payments June',
    'SUPPLIER',
    '/uploads/supplier_june_2026.csv',
    NULL,
    'PENDING',
    (SELECT id FROM users WHERE email = 'admin@reconiq.com'),
    0,
    0,
    0,
    0,
    NULL,
    NULL,
    NOW() - INTERVAL '5 minutes',
    NOW() - INTERVAL '5 minutes',
    0
);

-- Insert test transactions
DO $$
DECLARE
    completed_job_id UUID;
    processing_job_id UUID;
    admin_user_id UUID;
BEGIN
    -- Get job IDs
    SELECT id INTO completed_job_id FROM reconciliation_jobs WHERE status = 'COMPLETED' LIMIT 1;
    SELECT id INTO processing_job_id FROM reconciliation_jobs WHERE status = 'PROCESSING' LIMIT 1;
    SELECT id INTO admin_user_id FROM users WHERE email = 'admin@reconiq.com';

    -- Insert matched transactions for completed job
    FOR i IN 1..20 LOOP
        INSERT INTO transactions (
            id, job_id, source_system, external_id, transaction_date,
            reference_number, description, amount, currency, status,
            matched_transaction_id, match_confidence_score,
            created_at, updated_at, created_by, updated_by, version
        ) VALUES (
            gen_random_uuid(),
            completed_job_id,
            CASE WHEN i % 2 = 0 THEN 'BANK_A' ELSE 'ERP_SYSTEM' END,
            'TXN-' || LPAD(i::TEXT, 6, '0'),
            CURRENT_DATE - (i % 30),
            'REF-' || LPAD((10000 + i)::TEXT, 6, '0'),
            CASE
                WHEN i % 4 = 0 THEN 'Payment from Customer ' || i
                WHEN i % 4 = 1 THEN 'Invoice Payment INV-' || i
                WHEN i % 4 = 2 THEN 'Supplier Payment SUP-' || i
                ELSE 'Wire Transfer WT-' || i
            END,
            (1000 + (i * 234.56))::NUMERIC(15,2),
            'SAR',
            'MATCHED',
            NULL,
            95.5 + (i % 5),
            NOW() - INTERVAL '2 hours',
            NOW() - INTERVAL '1 hour 45 minutes',
            admin_user_id,
            admin_user_id,
            0
        );
    END LOOP;

    -- Insert unmatched transactions
    FOR i IN 21..25 LOOP
        INSERT INTO transactions (
            id, job_id, source_system, external_id, transaction_date,
            reference_number, description, amount, currency, status,
            matched_transaction_id, match_confidence_score,
            created_at, updated_at, created_by, updated_by, version
        ) VALUES (
            gen_random_uuid(),
            completed_job_id,
            'BANK_A',
            'TXN-' || LPAD(i::TEXT, 6, '0'),
            CURRENT_DATE - (i % 30),
            'REF-' || LPAD((10000 + i)::TEXT, 6, '0'),
            'Unmatched Transaction ' || i,
            (5000 + (i * 156.78))::NUMERIC(15,2),
            'SAR',
            'UNMATCHED',
            NULL,
            NULL,
            NOW() - INTERVAL '2 hours',
            NOW() - INTERVAL '1 hour 45 minutes',
            admin_user_id,
            admin_user_id,
            0
        );
    END LOOP;

    -- Insert processing transactions
    FOR i IN 1..15 LOOP
        INSERT INTO transactions (
            id, job_id, source_system, external_id, transaction_date,
            reference_number, description, amount, currency, status,
            matched_transaction_id, match_confidence_score,
            created_at, updated_at, created_by, updated_by, version
        ) VALUES (
            gen_random_uuid(),
            processing_job_id,
            CASE WHEN i % 2 = 0 THEN 'GATEWAY' ELSE 'ACCOUNTING' END,
            'PROC-' || LPAD(i::TEXT, 6, '0'),
            CURRENT_DATE - (i % 15),
            'REF-' || LPAD((20000 + i)::TEXT, 6, '0'),
            'Processing Transaction ' || i,
            (2000 + (i * 345.67))::NUMERIC(15,2),
            'SAR',
            CASE WHEN i % 3 = 0 THEN 'MATCHED' ELSE 'PENDING' END,
            NULL,
            CASE WHEN i % 3 = 0 THEN 92.3 ELSE NULL END,
            NOW() - INTERVAL '30 minutes',
            NOW(),
            admin_user_id,
            admin_user_id,
            0
        );
    END LOOP;
END $$;

-- Insert reconciliation exceptions
DO $$
DECLARE
    completed_job_id UUID;
    admin_user_id UUID;
    txn_id UUID;
BEGIN
    SELECT id INTO completed_job_id FROM reconciliation_jobs WHERE status = 'COMPLETED' LIMIT 1;
    SELECT id INTO admin_user_id FROM users WHERE email = 'admin@reconiq.com';

    -- Get an unmatched transaction
    SELECT id INTO txn_id FROM transactions WHERE status = 'UNMATCHED' LIMIT 1;

    -- Exception 1: Amount Mismatch
    INSERT INTO reconciliation_exceptions (
        id, job_id, transaction_id, exception_type, severity,
        source_value, target_value, difference_amount,
        description, status, resolution_notes,
        created_at, updated_at, resolved_at, resolved_by, version
    ) VALUES (
        gen_random_uuid(),
        completed_job_id,
        txn_id,
        'AMOUNT_MISMATCH',
        'CRITICAL',
        '15000.00',
        '15500.00',
        500.00,
        'Transaction amount does not match between bank statement (SAR 15,000) and ERP system (SAR 15,500). Potential data entry error or missing fee.',
        'OPEN',
        NULL,
        NOW() - INTERVAL '1 hour 30 minutes',
        NOW() - INTERVAL '1 hour 30 minutes',
        NULL,
        NULL,
        0
    );

    -- Exception 2: Missing Record
    SELECT id INTO txn_id FROM transactions WHERE status = 'UNMATCHED' OFFSET 1 LIMIT 1;
    INSERT INTO reconciliation_exceptions (
        id, job_id, transaction_id, exception_type, severity,
        source_value, target_value, difference_amount,
        description, status, resolution_notes,
        created_at, updated_at, resolved_at, resolved_by, version
    ) VALUES (
        gen_random_uuid(),
        completed_job_id,
        txn_id,
        'MISSING_RECORD',
        'HIGH',
        'REF-12346',
        'N/A',
        8500.00,
        'Record exists in bank statement (REF-12346, SAR 8,500) but not found in ERP system. Possible recording delay or missing posting.',
        'OPEN',
        NULL,
        NOW() - INTERVAL '1 hour 15 minutes',
        NOW() - INTERVAL '1 hour 15 minutes',
        NULL,
        NULL,
        0
    );

    -- Exception 3: Date Error (Resolved)
    SELECT id INTO txn_id FROM transactions WHERE status = 'MATCHED' LIMIT 1;
    INSERT INTO reconciliation_exceptions (
        id, job_id, transaction_id, exception_type, severity,
        source_value, target_value, difference_amount,
        description, status, resolution_notes,
        created_at, updated_at, resolved_at, resolved_by, version
    ) VALUES (
        gen_random_uuid(),
        completed_job_id,
        txn_id,
        'DATE_MISMATCH',
        'MEDIUM',
        '2026-06-14',
        '2026-06-15',
        0.00,
        'Transaction dates do not match. Bank: June 14, ERP: June 15. One-day difference due to cut-off time.',
        'RESOLVED',
        'Verified with accounting team. One-day difference is acceptable due to batch processing cutoff at 5 PM. Exception approved.',
        NOW() - INTERVAL '2 days',
        NOW() - INTERVAL '1 day',
        NOW() - INTERVAL '1 day',
        admin_user_id,
        0
    );

    -- Exception 4: Duplicate Entry
    SELECT id INTO txn_id FROM transactions WHERE status = 'MATCHED' OFFSET 1 LIMIT 1;
    INSERT INTO reconciliation_exceptions (
        id, job_id, transaction_id, exception_type, severity,
        source_value, target_value, difference_amount,
        description, status, resolution_notes,
        created_at, updated_at, resolved_at, resolved_by, version
    ) VALUES (
        gen_random_uuid(),
        completed_job_id,
        txn_id,
        'DUPLICATE',
        'LOW',
        'REF-12348',
        'REF-12348',
        0.00,
        'Potential duplicate transaction found with same reference number REF-12348 appearing twice in source system.',
        'OPEN',
        NULL,
        NOW() - INTERVAL '50 minutes',
        NOW() - INTERVAL '50 minutes',
        NULL,
        NULL,
        0
    );

    -- Exception 5: Reference Mismatch
    SELECT id INTO txn_id FROM transactions WHERE status = 'UNMATCHED' OFFSET 2 LIMIT 1;
    INSERT INTO reconciliation_exceptions (
        id, job_id, transaction_id, exception_type, severity,
        source_value, target_value, difference_amount,
        description, status, resolution_notes,
        created_at, updated_at, resolved_at, resolved_by, version
    ) VALUES (
        gen_random_uuid(),
        completed_job_id,
        txn_id,
        'REFERENCE_MISMATCH',
        'MEDIUM',
        'REF-10234',
        'REF-10235',
        0.00,
        'Reference number mismatch. Source: REF-10234, Target: REF-10235. Numbers are very similar, possible typo.',
        'OPEN',
        NULL,
        NOW() - INTERVAL '40 minutes',
        NOW() - INTERVAL '40 minutes',
        NULL,
        NULL,
        0
    );
END $$;

-- Insert audit log entries
DO $$
DECLARE
    admin_user_id UUID;
    completed_job_id UUID;
BEGIN
    SELECT id INTO admin_user_id FROM users WHERE email = 'admin@reconiq.com';
    SELECT id INTO completed_job_id FROM reconciliation_jobs WHERE status = 'COMPLETED' LIMIT 1;

    -- Audit log entries
    INSERT INTO audit_log (id, entity_type, entity_id, action, user_id, username, details, timestamp, ip_address)
    VALUES
    (gen_random_uuid(), 'RECONCILIATION_JOB', completed_job_id::TEXT, 'COMPLETED', admin_user_id, 'admin@reconiq.com',
     'Reconciliation job completed successfully with 98% match rate', NOW() - INTERVAL '1 hour 45 minutes', '127.0.0.1'),

    (gen_random_uuid(), 'EXCEPTION', (SELECT id::TEXT FROM reconciliation_exceptions WHERE exception_type = 'DATE_MISMATCH'),
     'RESOLVED', admin_user_id, 'admin@reconiq.com',
     'Date mismatch exception resolved - approved by accounting team', NOW() - INTERVAL '1 day', '127.0.0.1'),

    (gen_random_uuid(), 'FILE_UPLOAD', completed_job_id::TEXT, 'UPLOADED', admin_user_id, 'admin@reconiq.com',
     'Uploaded file: bank_june_2026.csv (1,250 records)', NOW() - INTERVAL '2 hours', '127.0.0.1'),

    (gen_random_uuid(), 'RECONCILIATION_JOB', completed_job_id::TEXT, 'STARTED', admin_user_id, 'admin@reconiq.com',
     'Started reconciliation job for June 2026 bank statements', NOW() - INTERVAL '2 hours', '127.0.0.1');
END $$;

-- Verify data
SELECT 'Reconciliation Jobs:' AS summary, COUNT(*) AS count FROM reconciliation_jobs
UNION ALL
SELECT 'Transactions:', COUNT(*) FROM transactions
UNION ALL
SELECT 'Exceptions:', COUNT(*) FROM reconciliation_exceptions
UNION ALL
SELECT 'Audit Logs:', COUNT(*) FROM audit_log WHERE entity_type != 'USER';

-- Show summary by status
SELECT 'Job Status Summary:' AS info, status, COUNT(*) AS count
FROM reconciliation_jobs
GROUP BY status;

SELECT 'Transaction Status Summary:' AS info, status, COUNT(*) AS count
FROM transactions
GROUP BY status;

SELECT 'Exception Status Summary:' AS info, status, COUNT(*) AS count
FROM reconciliation_exceptions
GROUP BY status;

