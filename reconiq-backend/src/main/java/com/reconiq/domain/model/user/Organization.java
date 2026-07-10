package com.reconiq.domain.model.user;

import com.reconiq.domain.valueobject.OrganizationId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Organization domain aggregate
 * Represents a tenant organization in the multi-tenant system
 */
@Getter
@Builder
public class Organization {
    private final OrganizationId id;
    private final String name;
    private final String code;
    private final String industry;
    private final String country;
    private final String timezone;
    private final String contactEmail;
    private final Boolean isActive;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final Integer maxUsers;
    private final Integer currentUsers;
    private final Long version;

    /**
     * Factory method to create a new organization
     */
    public static Organization create(
            String name,
            String code,
            String industry,
            String country,
            String timezone,
            String contactEmail,
            Integer maxUsers
    ) {
        validateName(name);
        validateCode(code);
        validateContactEmail(contactEmail);

        return Organization.builder()
                .id(OrganizationId.generate())
                .name(name.trim())
                .code(code.toUpperCase().trim())
                .industry(industry)
                .country(country)
                .timezone(timezone != null ? timezone : "UTC")
                .contactEmail(contactEmail.toLowerCase().trim())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .maxUsers(maxUsers != null ? maxUsers : 10)
                .currentUsers(0)
                .version(null)
                .build();
    }

    /**
     * Factory method to reconstitute organization from persistence
     */
    public static Organization reconstitute(
            OrganizationId id,
            String name,
            String code,
            String industry,
            String country,
            String timezone,
            String contactEmail,
            Boolean isActive,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer maxUsers,
            Integer currentUsers,
            Long version
    ) {
        return Organization.builder()
                .id(id)
                .name(name)
                .code(code)
                .industry(industry)
                .country(country)
                .timezone(timezone)
                .contactEmail(contactEmail)
                .isActive(isActive)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .maxUsers(maxUsers)
                .currentUsers(currentUsers)
                .version(version)
                .build();
    }

    /**
     * Update organization details
     */
    public Organization update(
            String name,
            String industry,
            String country,
            String timezone,
            String contactEmail
    ) {
        validateName(name);
        validateContactEmail(contactEmail);

        return Organization.builder()
                .id(this.id)
                .name(name.trim())
                .code(this.code)
                .industry(industry)
                .country(country)
                .timezone(timezone)
                .contactEmail(contactEmail.toLowerCase().trim())
                .isActive(this.isActive)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .maxUsers(this.maxUsers)
                .currentUsers(this.currentUsers)
                .version(this.version)
                .build();
    }

    /**
     * Increment user count
     */
    public Organization incrementUserCount() {
        if (currentUsers >= maxUsers) {
            throw new IllegalStateException(
                    "Cannot add more users. Maximum user limit (" + maxUsers + ") reached."
            );
        }

        return Organization.builder()
                .id(this.id)
                .name(this.name)
                .code(this.code)
                .industry(this.industry)
                .country(this.country)
                .timezone(this.timezone)
                .contactEmail(this.contactEmail)
                .isActive(this.isActive)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .maxUsers(this.maxUsers)
                .currentUsers(this.currentUsers + 1)
                .version(this.version)
                .build();
    }

    /**
     * Decrement user count
     */
    public Organization decrementUserCount() {
        if (currentUsers <= 0) {
            throw new IllegalStateException("Cannot decrement user count below 0");
        }

        return Organization.builder()
                .id(this.id)
                .name(this.name)
                .code(this.code)
                .industry(this.industry)
                .country(this.country)
                .timezone(this.timezone)
                .contactEmail(this.contactEmail)
                .isActive(this.isActive)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .maxUsers(this.maxUsers)
                .currentUsers(this.currentUsers - 1)
                .version(this.version)
                .build();
    }

    /**
     * Activate organization
     */
    public Organization activate() {
        return Organization.builder()
                .id(this.id)
                .name(this.name)
                .code(this.code)
                .industry(this.industry)
                .country(this.country)
                .timezone(this.timezone)
                .contactEmail(this.contactEmail)
                .isActive(true)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .maxUsers(this.maxUsers)
                .currentUsers(this.currentUsers)
                .version(this.version)
                .build();
    }

    /**
     * Deactivate organization
     */
    public Organization deactivate() {
        return Organization.builder()
                .id(this.id)
                .name(this.name)
                .code(this.code)
                .industry(this.industry)
                .country(this.country)
                .timezone(this.timezone)
                .contactEmail(this.contactEmail)
                .isActive(false)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .maxUsers(this.maxUsers)
                .currentUsers(this.currentUsers)
                .version(this.version)
                .build();
    }

    /**
     * Check if organization can add more users
     */
    public boolean canAddMoreUsers() {
        return isActive && currentUsers < maxUsers;
    }

    // Validation methods
    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Organization name cannot be null or empty");
        }
        if (name.length() < 2) {
            throw new IllegalArgumentException("Organization name must be at least 2 characters");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Organization name must not exceed 100 characters");
        }
    }

    private static void validateCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Organization code cannot be null or empty");
        }
        if (!code.matches("^[A-Z0-9_-]{2,20}$")) {
            throw new IllegalArgumentException(
                    "Organization code must be 2-20 characters (alphanumeric, underscore, hyphen)"
            );
        }
    }

    private static void validateContactEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Contact email cannot be null or empty");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
}

