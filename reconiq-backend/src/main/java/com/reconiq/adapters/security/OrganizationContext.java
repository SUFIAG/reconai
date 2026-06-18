package com.reconiq.adapters.security;

import lombok.extern.slf4j.Slf4j;

/**
 * Thread-local context for organization ID
 * Provides multi-tenant isolation at application layer
 *
 * SECURITY: Each request thread carries its organizationId from JWT
 * All queries should filter by this organizationId
 */
@Slf4j
public class OrganizationContext {

    private static final ThreadLocal<Long> ORGANIZATION_ID = new ThreadLocal<>();

    /**
     * Set current organization ID for this thread/request
     * Called by JwtAuthenticationFilter after JWT validation
     */
    public static void setOrganizationId(Long organizationId) {
        ORGANIZATION_ID.set(organizationId);
        log.debug("Organization context set: {}", organizationId);
    }

    /**
     * Get current organization ID for this thread/request
     * @throws SecurityException if no organization context set
     */
    public static Long getOrganizationId() {
        Long orgId = ORGANIZATION_ID.get();
        if (orgId == null) {
            throw new SecurityException("No organization context set for current request");
        }
        return orgId;
    }

    /**
     * Get current organization ID, return null if not set
     * Use this for optional organization filtering
     */
    public static Long getOrganizationIdOrNull() {
        return ORGANIZATION_ID.get();
    }

    /**
     * Check if organization context is set
     */
    public static boolean hasOrganizationContext() {
        return ORGANIZATION_ID.get() != null;
    }

    /**
     * Clear organization context
     * IMPORTANT: Must be called after request completes to prevent thread pool pollution
     */
    public static void clear() {
        ORGANIZATION_ID.remove();
        log.debug("Organization context cleared");
    }

    /**
     * Validate that requested resource belongs to current organization
     * @throws SecurityException if organizationId doesn't match current context
     */
    public static void validateOrganizationAccess(Long resourceOrganizationId) {
        Long currentOrgId = getOrganizationId();
        if (!currentOrgId.equals(resourceOrganizationId)) {
            log.warn("SECURITY VIOLATION: User from org {} attempted to access resource from org {}",
                    currentOrgId, resourceOrganizationId);
            throw new SecurityException(
                    "Access denied: Resource belongs to different organization");
        }
    }
}

