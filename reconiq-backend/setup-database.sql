-- ReconIQ Database Setup Script
-- Run this in PostgreSQL (psql, pgAdmin, DBeaver, etc.)

-- Step 1: Create database (if not exists)
CREATE DATABASE reconiq;

-- Step 2: Connect to the database
\c reconiq;

-- Step 3: Verify connection
SELECT current_database();

-- The application will automatically create tables via Flyway migrations
-- when you start the Spring Boot application.

-- To verify the database is ready:
-- 1. Check that this database exists
-- 2. Check that your user has access
-- 3. Start the Spring Boot application
-- 4. Flyway will create all tables automatically

-- After first run, you should see these tables:
-- - organizations
-- - users
-- - reconciliation_jobs
-- - reconciliation_matches
-- - reconciliation_exceptions
-- - flyway_schema_history

