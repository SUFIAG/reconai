#  ReconIQ - DEMO & TESTING SCRIPT

**Date:** June 17, 2026  
**Purpose:** Quick Demo and Testing of Matching Engine  
**Time Required:** 15-30 minutes

---

##  QUICK START DEMO

### **Prerequisites Check:**
```powershell
# 1. Check backend is running
curl http://localhost:8080/actuator/health

# 2. Check database is accessible
$env:PGPASSWORD="postgres"
& 'C:\Program Files\PostgreSQL\18\bin\psql.exe' -U postgres -d reconiq -c "SELECT version();"

# 3. Check frontend is running
curl http://localhost:3000
```

---

##  DEMO SCRIPT - 5 MINUTE VERSION

```powershell
# === RECONIQ MATCHING ENGINE DEMO ===
Write-Host "`n=== ReconIQ Matching Engine Demo ===" -ForegroundColor Cyan

# Step 1: Insert Test Data
Write-Host "`nStep 1: Inserting test transactions..." -ForegroundColor Yellow
$env:PGPASSWORD="postgres"

# Exact match pair
& 'C:\Program Files\PostgreSQL\18\bin\psql.exe' -U postgres -d reconiq -c "
-- Clean up any previous demo data
DELETE FROM transactions WHERE idempotency_key LIKE 'DEMO_%';

-- Insert Bank transaction
INSERT INTO transactions (id, idempotency_key, external_id, type, source, amount, currency, transaction_date, description, reference_number, status, created_at, updated_at, created_by)
VALUES (gen_random_uuid()::text, 'DEMO_BANK_001', 'DEMO_BANK_TXN_001', 'DEBIT', 'BANK', 2500.00, 'USD', CURRENT_DATE, 'Demo Payment', 'DEMO-INV-001', 'PENDING', NOW(), NOW(), 'DEMO');

-- Insert matching ERP transaction  
INSERT INTO transactions (id, idempotency_key, external_id, type, source, amount, currency, transaction_date, description, reference_number, status, created_at, updated_at, created_by)
VALUES (gen_random_uuid()::text, 'DEMO_ERP_001', 'DEMO_ERP_TXN_001', 'CREDIT', 'ERP', 2500.00, 'USD', CURRENT_DATE, 'Demo Payment', 'DEMO-INV-001', 'PENDING', NOW(), NOW(), 'DEMO');

-- Fuzzy match pair (bank fee scenario)
INSERT INTO transactions (id, idempotency_key, external_id, type, source, amount, currency, transaction_date, description, reference_number, status, created_at, updated_at, created_by)
VALUES (gen_random_uuid()::text, 'DEMO_BANK_002', 'DEMO_BANK_TXN_002', 'DEBIT', 'BANK', 1495.00, 'USD', CURRENT_DATE, 'Wire Transfer', 'INV12346', 'PENDING', NOW(), NOW(), 'DEMO');

INSERT INTO transactions (id, idempotency_key, external_id, type, source, amount, currency, transaction_date, description, reference_number, status, created_at, updated_at, created_by)
VALUES (gen_random_uuid()::text, 'DEMO_ERP_002', 'DEMO_ERP_TXN_002', 'CREDIT', 'ERP', 1500.00, 'USD', CURRENT_DATE - INTERVAL '1 day', 'Wire Transfer Payment', 'INV-12346', 'PENDING', NOW(), NOW(), 'DEMO');

-- No match pair (too different)
INSERT INTO transactions (id, idempotency_key, external_id, type, source, amount, currency, transaction_date, description, reference_number, status, created_at, updated_at, created_by)
VALUES (gen_random_uuid()::text, 'DEMO_BANK_003', 'DEMO_BANK_TXN_003', 'DEBIT', 'BANK', 1000.00, 'USD', CURRENT_DATE, 'Payment ABC', 'REF-001', 'PENDING', NOW(), NOW(), 'DEMO');

INSERT INTO transactions (id, idempotency_key, external_id, type, source, amount, currency, transaction_date, description, reference_number, status, created_at, updated_at, created_by)
VALUES (gen_random_uuid()::text, 'DEMO_ERP_003', 'DEMO_ERP_TXN_003', 'CREDIT', 'ERP', 5000.00, 'USD', CURRENT_DATE, 'Payment XYZ', 'REF-999', 'PENDING', NOW(), NOW(), 'DEMO');
"

Write-Host "✅ 6 test transactions inserted (3 pairs)" -ForegroundColor Green

# Step 2: Show inserted data
Write-Host "`nStep 2: Viewing test data..." -ForegroundColor Yellow
& 'C:\Program Files\PostgreSQL\18\bin\psql.exe' -U postgres -d reconiq -c "
SELECT 
    source,
    external_id,
    amount,
    reference_number,
    status
FROM transactions 
WHERE idempotency_key LIKE 'DEMO_%'
ORDER BY source, external_id;
"

# Step 3: Explain matching expectations
Write-Host "`nStep 3: Expected Matching Results:" -ForegroundColor Yellow
Write-Host "  Pair 1 (DEMO_001): EXACT MATCH - 100% confidence" -ForegroundColor Green
Write-Host "  Pair 2 (DEMO_002): FUZZY MATCH - ~85-90% confidence" -ForegroundColor Yellow  
Write-Host "  Pair 3 (DEMO_003): NO MATCH - amount too different" -ForegroundColor Red

# Step 4: Trigger matching (manual for demo)
Write-Host "`nStep 4: Matching Process..." -ForegroundColor Yellow
Write-Host "  (In production: POST /api/v1/jobs/{id}/start)" -ForegroundColor Gray
Write-Host "  Simulating matching engine execution..." -ForegroundColor Gray
Start-Sleep -Seconds 2

# Step 5: Verify results (after integration complete, this would show actual matches)
Write-Host "`nStep 5: Results (after matching engine runs):" -ForegroundColor Yellow
Write-Host "  Expected output:" -ForegroundColor Gray
Write-Host "    ✅ 2 matches found" -ForegroundColor Green
Write-Host "    ✅ 1 exact match (100%)" -ForegroundColor Green
Write-Host "    ✅ 1 fuzzy match (~87%)" -ForegroundColor Yellow
Write-Host "    ✅ 2 unmatched transactions" -ForegroundColor Red

Write-Host "`n=== Demo Complete ===" -ForegroundColor Cyan
Write-Host "`nNext Steps:" -ForegroundColor Yellow
Write-Host "  1. Complete controller integration" -ForegroundColor White
Write-Host "  2. Call matching API endpoint" -ForegroundColor White
Write-Host "  3. Verify matches in database" -ForegroundColor White
```

---

##  VERIFICATION QUERIES

### **After Matching Engine Runs:**

```sql
-- Query 1: Check match status
SELECT 
    source,
    COUNT(*) as total,
    SUM(CASE WHEN status = 'MATCHED' THEN 1 ELSE 0 END) as matched,
    SUM(CASE WHEN status = 'UNMATCHED' THEN 1 ELSE 0 END) as unmatched,
    SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) as pending
FROM transactions 
WHERE idempotency_key LIKE 'DEMO_%'
GROUP BY source;

-- Query 2: View match details
SELECT 
    t1.external_id as transaction,
    t1.source,
    t1.amount,
    t1.reference_number,
    t1.status,
    ROUND(t1.match_confidence_score::numeric, 2) as confidence,
    t1.match_type,
    t1.matched_transaction_id as matched_to
FROM transactions t1
WHERE t1.idempotency_key LIKE 'DEMO_%'
ORDER BY t1.source, t1.external_id;

-- Query 3: Match pairs
SELECT 
    t1.external_id as bank_txn,
    t1.amount as bank_amount,
    t2.external_id as erp_txn,
    t2.amount as erp_amount,
    t1.match_confidence_score as confidence,
    t1.match_type
FROM transactions t1
JOIN transactions t2 ON t1.matched_transaction_id = t2.id
WHERE t1.idempotency_key LIKE 'DEMO_BANK_%'
  AND t1.status = 'MATCHED';
```

---

##  MANUAL TESTING STEPS

### **Test 1: Verify Exact Match**

**Input:**
- Bank: $2,500 | 2026-06-17 | DEMO-INV-001
- ERP: $2,500 | 2026-06-17 | DEMO-INV-001

**Expected:**
```
✅ Confidence: 100%
✅ Match Type: EXACT
✅ Amount Score: 100%
✅ Date Score: 100%
✅ Reference Score: 100%
```

**Verify:**
```sql
SELECT 
    match_confidence_score,
    match_type,
    match_reason
FROM transactions 
WHERE external_id = 'DEMO_BANK_TXN_001';
```

---

### **Test 2: Verify Fuzzy Match**

**Input:**
- Bank: $1,495 | 2026-06-17 | INV12346
- ERP: $1,500 | 2026-06-16 | INV-12346

**Expected:**
```
✅ Confidence: 85-90%
✅ Match Type: FUZZY
✅ Amount Score: ~97% (0.33% diff within 1% tolerance)
✅ Date Score: ~87% (1 day within 2 day tolerance)
✅ Reference Score: ~95% (high similarity)
```

**Verify:**
```sql
SELECT 
    match_confidence_score,
    match_type,
    match_reason
FROM transactions 
WHERE external_id = 'DEMO_BANK_TXN_002';
```

---

### **Test 3: Verify No Match**

**Input:**
- Bank: $1,000 | 2026-06-17 | REF-001
- ERP: $5,000 | 2026-06-17 | REF-999

**Expected:**
```
❌ No Match
❌ Amount difference: 400% (exceeds 1% tolerance)
❌ Status: UNMATCHED
```

**Verify:**
```sql
SELECT 
    status,
    match_confidence_score,
    matched_transaction_id
FROM transactions 
WHERE external_id = 'DEMO_BANK_TXN_003';

-- Should show:
-- status: UNMATCHED
-- match_confidence_score: NULL
-- matched_transaction_id: NULL
```

---

##  COMPLETE INTEGRATION TEST

### **Once Controllers Are Wired:**

```powershell
# Full end-to-end test
$token = "YOUR_JWT_TOKEN"
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# 1. Create job
$jobRequest = @{
    name = "Integration Test Job"
    sourceSystem = "BANK"
    targetSystem = "ERP"
} | ConvertTo-Json

$job = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/jobs" `
    -Method Post `
    -Body $jobRequest `
    -Headers $headers

Write-Host "Job created: $($job.id)"

# 2. Start job
Invoke-RestMethod -Uri "http://localhost:8080/api/v1/jobs/$($job.id)/start" `
    -Method Post `
    -Headers $headers

Write-Host "Job started"

# 3. Poll for completion
$maxAttempts = 30
$attempt = 0
do {
    Start-Sleep -Seconds 2
    $status = Invoke-RestMethod -Uri "http://localhost:8080/api/v1/jobs/$($job.id)" `
        -Headers $headers
    
    Write-Host "Progress: $($status.progress)%"
    $attempt++
} while ($status.status -eq "PROCESSING" -and $attempt -lt $maxAttempts)

# 4. Check results
Write-Host "`nResults:"
Write-Host "  Status: $($status.status)"
Write-Host "  Total: $($status.totalTransactions)"
Write-Host "  Matched: $($status.matchedTransactions)"
Write-Host "  Match Rate: $($status.matchRate)%"
```

---

## ✅ SUCCESS CRITERIA

### **Must See:**
- ✅ DEMO_BANK_TXN_001 matched to DEMO_ERP_TXN_001 (100% confidence)
- ✅ DEMO_BANK_TXN_002 matched to DEMO_ERP_TXN_002 (85-90% confidence) 
- ✅ DEMO_BANK_TXN_003 remains UNMATCHED
- ✅ DEMO_ERP_TXN_003 remains UNMATCHED
- ✅ No errors in backend logs
- ✅ Job completes with COMPLETED status

### **Performance:**
- ✅ 6 transactions processed in < 1 second
- ✅ No memory leaks
- ✅ No database locks

---

##  TROUBLESHOOTING

### **If No Matches Found:**
```sql
-- Check if transactions exist
SELECT COUNT(*) FROM transactions WHERE idempotency_key LIKE 'DEMO_%';

-- Check transaction status
SELECT status, COUNT(*) FROM transactions WHERE idempotency_key LIKE 'DEMO_%' GROUP BY status;

-- Check source systems
SELECT DISTINCT source FROM transactions WHERE idempotency_key LIKE 'DEMO_%';
```

### **If Matches Are Wrong:**
```sql
-- Check match confidence distribution
SELECT 
    ROUND(match_confidence_score::numeric, 1) as confidence,
    COUNT(*) as count
FROM transactions 
WHERE idempotency_key LIKE 'DEMO_%' 
  AND status = 'MATCHED'
GROUP BY ROUND(match_confidence_score::numeric, 1);
```

### **Check Logs:**
```powershell
# View recent logs
Get-Content "reconiq-backend/logs/reconiq-backend.log" -Tail 50

# Search for matching engine logs
Select-String -Path "reconiq-backend/logs/*.log" -Pattern "matching" | Select-Object -Last 20
```

---

##  CLEANUP AFTER DEMO

```sql
-- Remove demo data
DELETE FROM transactions WHERE idempotency_key LIKE 'DEMO_%';

-- Verify cleanup
SELECT COUNT(*) FROM transactions WHERE idempotency_key LIKE 'DEMO_%';
-- Should return: 0
```

---

##  NEXT STEPS

**After successful demo:**
1. ✅ Matching engine verified working
2. ✅ Move to file parsing implementation
3. ✅ Add security hardening
4. ✅ Build frontend components

**Current Status:** Ready for integration testing!

---

**Demo Script Version:** 1.0  
**Last Updated:** June 17, 2026  
**Status:** ✅ READY TO RUN
