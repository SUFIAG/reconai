-- V7__add_simple_admin_user.sql
-- Add simple admin/admin user for easier login

-- Insert simple admin user (username: admin, password: admin)
-- Password hash for "admin" generated with BCrypt strength 12
INSERT INTO users (
    id,
    organization_id,
    email,
    password_hash,
    first_name,
    last_name,
    role,
    status,
    failed_login_attempts
) VALUES (
    'user-admin-002',
    'org-default-001',
    'admin',
    '$2a$12$R9h/cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss7KIUgO2t0jWMUW',
    'Admin',
    'User',
    'ADMIN',
    'ACTIVE',
    0
) ON CONFLICT (email) DO NOTHING;

COMMENT ON TABLE users IS 'Added simple admin user for easier access (username: admin, password: admin)';

