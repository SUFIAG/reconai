package com.reconiq.domain.enums;

/**
 * User roles with hierarchical permissions
 */
public enum UserRole {
    /**
     * System administrator with full access
     */
    ADMIN,

    /**
     * Finance analyst who can upload files and review exceptions
     */
    FINANCE_ANALYST,

    /**
     * Reviewer who approves/rejects exception resolutions
     */
    REVIEWER,

    /**
     * Auditor with read-only access to all data
     */
    AUDITOR,

    /**
     * Basic user with limited access
     */
    USER;

    /**
     * Check if this role has admin privileges
     */
    public boolean isAdmin() {
        return this == ADMIN;
    }

    /**
     * Check if this role can review exceptions
     */
    public boolean canReview() {
        return this == ADMIN || this == REVIEWER || this == FINANCE_ANALYST;
    }

    /**
     * Check if this role can upload files
     */
    public boolean canUpload() {
        return this == ADMIN || this == FINANCE_ANALYST;
    }

    /**
     * Check if this role has read-only access
     */
    public boolean isReadOnly() {
        return this == AUDITOR;
    }
}

