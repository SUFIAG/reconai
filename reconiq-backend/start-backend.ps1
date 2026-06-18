# ReconIQ Backend Startup Script (PowerShell)
Write-Host "Starting ReconIQ Backend..." -ForegroundColor Green
Write-Host ""

# Set environment variables
$env:DB_HOST = "localhost"
$env:DB_PORT = "5432"
$env:DB_NAME = "reconiq"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "postgres"
$env:JWT_SECRET = "my-super-secret-jwt-key-for-reconiq-development-only-256-bits"
$env:AI_PROVIDER = "mock"
$env:AI_API_KEY = ""
$env:UPLOAD_DIR = "./data/uploads"
$env:LOG_LEVEL = "DEBUG"
$env:ENVIRONMENT = "local"

Write-Host "Environment variables loaded." -ForegroundColor Green
Write-Host "Starting Spring Boot application..." -ForegroundColor Green
Write-Host ""

# Start the application
.\mvnw.cmd spring-boot:run

