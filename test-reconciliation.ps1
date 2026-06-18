# ReconIQ Reconciliation Test Script
# Tests the complete reconciliation workflow

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "ReconIQ Reconciliation Test Script" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# Configuration
$baseUrl = "http://localhost:8080"
$loginUrl = "$baseUrl/api/auth/login"
$healthUrl = "$baseUrl/actuator/health"
$jobsUrl = "$baseUrl/api/v1/jobs"

# Test credentials
$username = "admin@reconiq.com"
$password = "Admin@123"

# Step 1: Health Check
Write-Host "Step 1: Checking backend health..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri $healthUrl -Method Get
    if ($health.status -eq "UP") {
        Write-Host "✅ Backend is healthy!" -ForegroundColor Green
    } else {
        Write-Host "❌ Backend health check failed" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ Cannot connect to backend at $baseUrl" -ForegroundColor Red
    Write-Host "   Make sure backend is running: .\mvnw.cmd spring-boot:run" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 2: Login
Write-Host "Step 2: Logging in as $username..." -ForegroundColor Yellow
try {
    $loginBody = @{
        email = $username
        password = $password
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri $loginUrl -Method Post -Body $loginBody -ContentType "application/json"
    $token = $loginResponse.token

    if ($token) {
        Write-Host "✅ Login successful!" -ForegroundColor Green
        Write-Host "   Token: $($token.Substring(0, 20))..." -ForegroundColor Gray
    } else {
        Write-Host "❌ Login failed - no token received" -ForegroundColor Red
        exit 1
    }
} catch {
    Write-Host "❌ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Step 3: Get Job Statistics
Write-Host "Step 3: Fetching job statistics..." -ForegroundColor Yellow
try {
    $headers = @{
        "Authorization" = "Bearer $token"
    }

    $stats = Invoke-RestMethod -Uri "$jobsUrl/statistics" -Method Get -Headers $headers

    Write-Host "✅ Job Statistics:" -ForegroundColor Green
    Write-Host "   Total Jobs: $($stats.total)" -ForegroundColor White
    Write-Host "   Pending: $($stats.pending)" -ForegroundColor Cyan
    Write-Host "   Processing: $($stats.processing)" -ForegroundColor Yellow
    Write-Host "   Completed: $($stats.completed)" -ForegroundColor Green
    Write-Host "   Failed: $($stats.failed)" -ForegroundColor Red
} catch {
    Write-Host "⚠️ Could not fetch statistics: $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host ""

# Step 4: Get All Jobs
Write-Host "Step 4: Fetching all jobs..." -ForegroundColor Yellow
try {
    $jobs = Invoke-RestMethod -Uri "$jobsUrl" -Method Get -Headers $headers

    if ($jobs.content) {
        Write-Host "✅ Found $($jobs.totalElements) job(s)" -ForegroundColor Green

        if ($jobs.totalElements -gt 0) {
            Write-Host ""
            Write-Host "Recent Jobs:" -ForegroundColor Cyan
            foreach ($job in $jobs.content | Select-Object -First 5) {
                Write-Host "   Job ID: $($job.id)" -ForegroundColor White
                Write-Host "   File: $($job.fileName)" -ForegroundColor Gray
                Write-Host "   Status: $($job.status)" -ForegroundColor $(
                    switch ($job.status) {
                        "COMPLETED" { "Green" }
                        "PROCESSING" { "Yellow" }
                        "FAILED" { "Red" }
                        default { "White" }
                    }
                )
                Write-Host "   Matched: $($job.matchedCount)" -ForegroundColor Green
                Write-Host "   Unmatched: $($job.unmatchedCount)" -ForegroundColor Yellow
                Write-Host ""
            }
        }
    } else {
        Write-Host "✅ No jobs found (this is normal for a new system)" -ForegroundColor Green
    }
} catch {
    Write-Host "⚠️ Could not fetch jobs: $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host ""

# Step 5: Test Matching Engine (if there are pending jobs)
Write-Host "Step 5: Looking for pending jobs to process..." -ForegroundColor Yellow
try {
    $pendingJobs = $jobs.content | Where-Object { $_.status -eq "PENDING" }

    if ($pendingJobs.Count -gt 0) {
        $jobToProcess = $pendingJobs[0]
        Write-Host "Found pending job: $($jobToProcess.id)" -ForegroundColor Cyan
        Write-Host "Would you like to start this job? (Y/N)" -ForegroundColor Yellow

        $response = Read-Host

        if ($response -eq "Y" -or $response -eq "y") {
            Write-Host "Starting job $($jobToProcess.id)..." -ForegroundColor Yellow

            $startResult = Invoke-RestMethod -Uri "$jobsUrl/$($jobToProcess.id)/start" -Method Post -Headers $headers

            Write-Host "✅ Job started successfully!" -ForegroundColor Green
            Write-Host "   Job will be processed asynchronously" -ForegroundColor Gray
            Write-Host "   Check status with: GET $jobsUrl/$($jobToProcess.id)" -ForegroundColor Gray
        }
    } else {
        Write-Host "No pending jobs to process" -ForegroundColor Gray
        Write-Host "To test reconciliation:" -ForegroundColor Yellow
        Write-Host "1. Upload CSV files through the frontend" -ForegroundColor White
        Write-Host "2. Or insert test transactions into the database" -ForegroundColor White
    }
} catch {
    Write-Host "⚠️ Error checking for pending jobs: $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Test Complete!" -ForegroundColor Green
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Yellow
Write-Host "1. Access frontend: http://localhost:3000" -ForegroundColor White
Write-Host "2. View Swagger docs: http://localhost:8080/swagger-ui.html" -ForegroundColor White
Write-Host "3. Upload CSV files to create reconciliation jobs" -ForegroundColor White
Write-Host ""

