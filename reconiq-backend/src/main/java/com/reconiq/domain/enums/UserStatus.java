package com.reconiq.domain.enums;

/**
 * User account status
 */
public enum UserStatus {
    /**
     * User account is active and can login
     */
    ACTIVE,

    /**
     * User account is inactive (suspended)
     */
    INACTIVE,

    /**
     * User account is pending email verification
     */
    PENDING_VERIFICATION,

    /**
     * User account is locked (too many failed attempts)
     */
    LOCKED,

    /**
     * User account is archived
     */
    ARCHIVED;

    public boolean canLogin() {
        return this == ACTIVE;
    }
}

