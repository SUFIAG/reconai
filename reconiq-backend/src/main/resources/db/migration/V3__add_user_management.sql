-- V3__add_user_management.sql
-- Migration for User and Organization tables

-- Create organizations table
CREATE TABLE IF NOT EXISTS organizations (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    industry VARCHAR(50),
    country VARCHAR(2),
    timezone VARCHAR(50) DEFAULT 'UTC',
    contact_email VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    max_users INTEGER NOT NULL DEFAULT 10,
    current_users INTEGER NOT NULL DEFAULT 0,
    version BIGINT DEFAULT 0
);

CREATE INDEX idx_org_code ON organizations(code);
CREATE INDEX idx_org_active ON organizations(is_active);

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    organization_id VARCHAR(36) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until TIMESTAMP,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_user_organization FOREIGN KEY (organization_id)
        REFERENCES organizations(id) ON DELETE CASCADE
);

CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_organization ON users(organization_id);
CREATE INDEX idx_user_status ON users(status);

-- Insert default organization for MVP
INSERT INTO organizations (
    id,
    name,
    code,
    industry,
    country,
    timezone,
    contact_email,
    is_active,
    max_users,
    current_users
) VALUES (
    'org-default-001',
    'ReconIQ Demo Organization',
    'DEMO',
    'Fintech',
    'SA',
    'Asia/Riyadh',
    'admin@reconiq.com',
    TRUE,
    100,
    1
) ON CONFLICT (code) DO NOTHING;

-- Insert default admin user (password: Admin@123)
-- Password hash generated with BCrypt strength 12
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
    'user-admin-001',
    'org-default-001',
    'admin@reconiq.com',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYVbHNlvXm6',
    'Admin',
    'User',
    'ADMIN',
    'ACTIVE',
    0
) ON CONFLICT (email) DO NOTHING;

-- Add comments for documentation
COMMENT ON TABLE organizations IS 'Multi-tenant organizations table';
COMMENT ON TABLE users IS 'System users with role-based access control';
COMMENT ON COLUMN users.password_hash IS 'BCrypt hashed password (strength 12)';
COMMENT ON COLUMN users.failed_login_attempts IS 'Counter for failed login attempts (locks after 5 failures)';
COMMENT ON COLUMN users.locked_until IS 'Account locked until this timestamp (30 minutes after 5 failures)';

