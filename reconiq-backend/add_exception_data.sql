-- =========================================
-- Add Exception Transactions to Database
-- =========================================

-- Insert Exception Status Transactions
INSERT INTO transactions (
    id, external_id, type, source, amount, currency,
    transaction_date, description, reference_number,
    status, match_confidence_score, matched_at,
    created_at, updated_at, created_by, idempotency_key, version
) VALUES
-- Exception 1: Amount Mismatch
('test-exc-001', 'EXC-TXN-001', 'CREDIT', 'BANK_A', 15000.00, 'SAR',
 CURRENT_DATE - 5, 'Amount mismatch between source and target', 'REF-EXC-001',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days',
 'admin@reconiq.com', 'idem-exc-001', 0),

-- Exception 2: Missing Record
('test-exc-002', 'EXC-TXN-002', 'DEBIT', 'ERP_SYSTEM', 8500.00, 'SAR',
 CURRENT_DATE - 4, 'Record exists in source but not in target', 'REF-EXC-002',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '4 days', NOW() - INTERVAL '4 days',
 'admin@reconiq.com', 'idem-exc-002', 0),

-- Exception 3: Date Discrepancy
('test-exc-003', 'EXC-TXN-003', 'CREDIT', 'GATEWAY', 25000.00, 'SAR',
 CURRENT_DATE - 3, 'Transaction date differs by more than 1 day', 'REF-EXC-003',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days',
 'admin@reconiq.com', 'idem-exc-003', 0),

-- Exception 4: Duplicate Transaction
('test-exc-004', 'EXC-TXN-004', 'DEBIT', 'BANK_A', 12300.00, 'SAR',
 CURRENT_DATE - 2, 'Multiple records found with same reference', 'REF-EXC-004',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days',
 'admin@reconiq.com', 'idem-exc-004', 0),

-- Exception 5: Currency Mismatch
('test-exc-005', 'EXC-TXN-005', 'CREDIT', 'ERP_SYSTEM', 5400.00, 'SAR',
 CURRENT_DATE - 1, 'Source currency USD does not match target currency SAR', 'REF-EXC-005',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day',
 'admin@reconiq.com', 'idem-exc-005', 0),

-- Exception 6: Reference Mismatch
('test-exc-006', 'EXC-TXN-006', 'DEBIT', 'BANK_A', 18900.00, 'SAR',
 CURRENT_DATE, 'Reference numbers do not match between systems', 'REF-EXC-006',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '6 hours', NOW() - INTERVAL '6 hours',
 'admin@reconiq.com', 'idem-exc-006', 0),

-- Exception 7: Invalid Type
('test-exc-007', 'EXC-TXN-007', 'CREDIT', 'GATEWAY', 7200.00, 'SAR',
 CURRENT_DATE, 'Transaction type not recognized by matching engine', 'REF-EXC-007',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '5 hours', NOW() - INTERVAL '5 hours',
 'admin@reconiq.com', 'idem-exc-007', 0),

-- Exception 8: Account Mismatch
('test-exc-008', 'EXC-TXN-008', 'DEBIT', 'ERP_SYSTEM', 31000.00, 'SAR',
 CURRENT_DATE, 'Account numbers differ between source and target', 'REF-EXC-008',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '4 hours', NOW() - INTERVAL '4 hours',
 'admin@reconiq.com', 'idem-exc-008', 0),

-- Exception 9: Status Mismatch
('test-exc-009', 'EXC-TXN-009', 'CREDIT', 'BANK_A', 9800.00, 'SAR',
 CURRENT_DATE, 'Transaction status differs between systems', 'REF-EXC-009',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '3 hours', NOW() - INTERVAL '3 hours',
 'admin@reconiq.com', 'idem-exc-009', 0),

-- Exception 10: Partial Match
('test-exc-010', 'EXC-TXN-010', 'DEBIT', 'GATEWAY', 14700.00, 'SAR',
 CURRENT_DATE, 'Amount differs by less than threshold but still flagged', 'REF-EXC-010',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '2 hours', NOW() - INTERVAL '2 hours',
 'admin@reconiq.com', 'idem-exc-010', 0),

-- Exception 11: Missing Field
('test-exc-011', 'EXC-TXN-011', 'CREDIT', 'ERP_SYSTEM', 22500.00, 'SAR',
 CURRENT_DATE, 'Required field is missing or empty in source data', 'REF-EXC-011',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '1 hour', NOW() - INTERVAL '1 hour',
 'admin@reconiq.com', 'idem-exc-011', 0),

-- Exception 12: Timing Issue
('test-exc-012', 'EXC-TXN-012', 'DEBIT', 'BANK_A', 6300.00, 'SAR',
 CURRENT_DATE, 'Transaction timestamps differ significantly', 'REF-EXC-012',
 'EXCEPTION', NULL, NULL,
 NOW() - INTERVAL '30 minutes', NOW() - INTERVAL '30 minutes',
 'admin@reconiq.com', 'idem-exc-012', 0);

-- Verify the insert
SELECT COUNT(*) as exception_count FROM transactions WHERE status = 'EXCEPTION';
SELECT id, external_id, amount, description FROM transactions WHERE status = 'EXCEPTION' ORDER BY created_at DESC;

