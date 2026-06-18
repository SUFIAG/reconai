-- Reset admin password to Admin@123
-- This SQL updates the password hash to a freshly generated BCrypt hash

-- Note: BCrypt hash for "Admin@123" with strength 12
-- Generated using: new BCryptPasswordEncoder(12).encode("Admin@123")
UPDATE users
SET password_hash = '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVbHNlvXm6',
    failed_login_attempts = 0,
    locked_until = NULL
WHERE email = 'admin@reconiq.com';

