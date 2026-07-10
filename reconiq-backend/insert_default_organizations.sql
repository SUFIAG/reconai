-- ==========================================
-- Insert Default Organizations for ReconIQ
-- ==========================================
-- Run this script to create test/default organizations
-- Users can register with these org codes or leave blank for DEFAULT

-- DEFAULT organization (auto-used when no code provided)
INSERT INTO organizations (name, code, status, max_users, current_user_count, created_at, updated_at, version)
VALUES (
    'Default Organization',
    'DEFAULT',
    'ACTIVE',
    1000,
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    0
) ON CONFLICT (code) DO NOTHING;

-- RECONIQ organization (for internal testing)
INSERT INTO organizations (name, code, status, max_users, current_user_count, created_at, updated_at, version)
VALUES (
    'ReconIQ Internal',
    'RECONIQ',
    'ACTIVE',
    100,
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    0
) ON CONFLICT (code) DO NOTHING;

-- Demo Bank A (for testing multi-tenant features)
INSERT INTO organizations (name, code, status, max_users, current_user_count, created_at, updated_at, version)
VALUES (
    'ABC Bank - Demo',
    'ABC-BANK',
    'ACTIVE',
    50,
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    0
) ON CONFLICT (code) DO NOTHING;

-- Demo Bank B (for testing multi-tenant features)
INSERT INTO organizations (name, code, status, max_users, current_user_count, created_at, updated_at, version)
VALUES (
    'XYZ Financial Services',
    'XYZ-FINANCE',
    'ACTIVE',
    50,
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    0
) ON CONFLICT (code) DO NOTHING;

-- Enterprise Demo (for testing enterprise features)
INSERT INTO organizations (name, code, status, max_users, current_user_count, created_at, updated_at, version)
VALUES (
    'Enterprise Corp',
    'ENTERPRISE',
    'ACTIVE',
    200,
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    0
) ON CONFLICT (code) DO NOTHING;

-- Display inserted organizations
SELECT 
    name,
    code,
    status,
    max_users,
    current_user_count,
    created_at
FROM organizations
ORDER BY created_at;
