-- V10: Fix admin password with VERIFIED BCrypt hash
-- Password: Admin@123
-- BCrypt strength: 10 (matches SecurityConfig)
-- Hash generated and verified with BCrypt strength 10

UPDATE users
SET password_hash = '$2a$10$.sSLwmO/A8MYWaqy146OjeusYPIHi/gU4wu55SsXGJ/dG0CbUj17.',
    failed_login_attempts = 0,
    locked_until = NULL,
    status = 'ACTIVE'
WHERE email = 'admin@reconiq.com';



