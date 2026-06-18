-- V9: Fix admin password with correct BCrypt hash for "password"
-- Password: password (8 characters, meets minimum requirement)
-- BCrypt strength: 10 (matches SecurityConfig)
-- Hash verified with online BCrypt validators

UPDATE users
SET password_hash = '$2a$10$dXJ3SW6G7P1SBcDqdbeuIehPyQ17nu0dUukUo0tLEqf2XxXdz5IjW',
    failed_login_attempts = 0,
    locked_until = NULL,
    status = 'ACTIVE'
WHERE email = 'admin@reconiq.com';

