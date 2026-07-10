# Load Exception Data into Database
# Run this script to populate the database with exception transactions

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "   ReconIQ - Load Exception Data" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

# Check if Docker container is running
$containerRunning = docker ps --filter "name=reconiq-postgres" --format "{{.Names}}" 2>$null

if (-not $containerRunning) {
    Write-Host "ERROR: PostgreSQL container 'reconiq-postgres' is not running!" -ForegroundColor Red
    Write-Host "Please start the database first using:" -ForegroundColor Yellow
    Write-Host "  cd reconiq-backend" -ForegroundColor Yellow
    Write-Host "  docker-compose up -d" -ForegroundColor Yellow
    exit 1
}

Write-Host "✓ Database container is running" -ForegroundColor Green
Write-Host ""

# Execute the SQL script
Write-Host "Loading exception data into database..." -ForegroundColor Yellow

$scriptPath = Join-Path $PSScriptRoot "add_exception_data.sql"

if (-not (Test-Path $scriptPath)) {
    Write-Host "ERROR: SQL script not found at: $scriptPath" -ForegroundColor Red
    exit 1
}

# Run the SQL script
docker exec -i reconiq-postgres psql -U reconiq_user -d reconiq_db -f /tmp/add_exception_data.sql 2>&1 | Out-Null

# Copy SQL file to container and execute
Get-Content $scriptPath | docker exec -i reconiq-postgres psql -U reconiq_user -d reconiq_db

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "=====================================" -ForegroundColor Green
    Write-Host "   ✓ SUCCESS!" -ForegroundColor Green
    Write-Host "=====================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Exception data has been loaded into the database." -ForegroundColor Green
    Write-Host "You should now see 12 exception transactions in the Exceptions page." -ForegroundColor Green
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "ERROR: Failed to load data. Check the error messages above." -ForegroundColor Red
    Write-Host ""
    exit 1
}

