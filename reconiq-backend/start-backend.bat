my @echo off
REM ReconIQ Backend Startup Script
echo Starting ReconIQ Backend...
echo.

REM Set environment variables from .env file
set DB_HOST=localhost
set DB_PORT=5432
set DB_NAME=reconiq
set DB_USERNAME=postgres
set DB_PASSWORD=postgres
set JWT_SECRET=my-super-secret-jwt-key-for-reconiq-development-only-256-bits
set AI_PROVIDER=mock
set AI_API_KEY=
set UPLOAD_DIR=./data/uploads
set LOG_LEVEL=DEBUG
set ENVIRONMENT=local

echo Environment variables loaded.
echo Starting Spring Boot application...
echo.

REM Start the application
mvnw.cmd spring-boot:run

pause

