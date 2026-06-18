-- V8__fix_admin_password.sql
-- Reset admin password to ensure it's correct for Admin@123

-- Update admin user password and reset any lock status
UPDATE users
SET password_hash = '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVbHNlvXm6',
    failed_login_attempts = 0,
    locked_until = NULL,
    status = 'ACTIVE'
WHERE email = 'admin@reconiq.com';

-- Verify the update
-- Password: Admin@123
-- Hash algorithm: BCrypt with strength 12

