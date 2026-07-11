package com.reconiq.domain.model.user;

import com.reconiq.domain.enums.UserRole;
import com.reconiq.domain.enums.UserStatus;
import com.reconiq.domain.valueobject.OrganizationId;
import com.reconiq.domain.valueobject.UserId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * User domain aggregate
 * Represents a system user with authentication and authorization
 */
@Getter
@Builder
public class User {
    private final UserId id;
    private final OrganizationId organizationId;
    private final String email;
    private final String passwordHash;
    private final String firstName;
    private final String lastName;
    private final UserRole role;
    private final UserStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime lastLoginAt;
    private final Integer failedLoginAttempts;
    private final LocalDateTime lockedUntil;
    private final String profilePictureUrl;
    private final Boolean twoFactorEnabled;
    private final String twoFactorSecret;
    private final String twoFactorBackupCodes;

    /**
     * Factory method to create a new user
     */
    public static User create(
            OrganizationId organizationId,
            String email,
            String passwordHash,
            String firstName,
            String lastName,
            UserRole role
    ) {
        validateEmail(email);
        validatePasswordHash(passwordHash);
        validateName(firstName, "First name");
        validateName(lastName, "Last name");

        return User.builder()
                .id(UserId.generate())
                .organizationId(organizationId)
                .email(email.toLowerCase().trim())
                .passwordHash(passwordHash)
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .role(role != null ? role : UserRole.USER)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .failedLoginAttempts(0)
                .profilePictureUrl(null)
                .build();
    }

    /**
     * Factory method to reconstitute user from persistence
     */
    public static User reconstitute(
            UserId id,
            OrganizationId organizationId,
            String email,
            String passwordHash,
            String firstName,
            String lastName,
            UserRole role,
            UserStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime lastLoginAt,
            Integer failedLoginAttempts,
            LocalDateTime lockedUntil,
            String profilePictureUrl
    ) {
        return User.builder()
                .id(id)
                .organizationId(organizationId)
                .email(email)
                .passwordHash(passwordHash)
                .firstName(firstName)
                .lastName(lastName)
                .role(role)
                .status(status)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .lastLoginAt(lastLoginAt)
                .failedLoginAttempts(failedLoginAttempts != null ? failedLoginAttempts : 0)
                .lockedUntil(lockedUntil)
                .profilePictureUrl(profilePictureUrl)
                .build();
    }

    /**
     * Record successful login
     */
    public User recordSuccessfulLogin() {
        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(this.status)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(LocalDateTime.now())
                .failedLoginAttempts(0)
                .lockedUntil(null)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Record failed login attempt
     */
    public User recordFailedLogin() {
        int attempts = this.failedLoginAttempts + 1;
        LocalDateTime lockedUntil = null;
        UserStatus newStatus = this.status;

        // Lock account after 5 failed attempts for 30 minutes
        if (attempts >= 5) {
            lockedUntil = LocalDateTime.now().plusMinutes(30);
            newStatus = UserStatus.LOCKED;
        }

        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(newStatus)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(attempts)
                .lockedUntil(lockedUntil)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Update user profile
     */
    public User updateProfile(String firstName, String lastName) {
        validateName(firstName, "First name");
        validateName(lastName, "Last name");

        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .role(this.role)
                .status(this.status)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(this.failedLoginAttempts)
                .lockedUntil(this.lockedUntil)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Update profile picture
     */
    public User updateProfilePicture(String profilePictureUrl) {
        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(this.status)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(this.failedLoginAttempts)
                .lockedUntil(this.lockedUntil)
                .profilePictureUrl(profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Enable 2FA
     */
    public User enableTwoFactor(String secret, String backupCodes) {
        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(this.status)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(this.failedLoginAttempts)
                .lockedUntil(this.lockedUntil)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(true)
                .twoFactorSecret(secret)
                .twoFactorBackupCodes(backupCodes)
                .build();
    }

    /**
     * Disable 2FA
     */
    public User disableTwoFactor() {
        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(this.status)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(this.failedLoginAttempts)
                .lockedUntil(this.lockedUntil)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(false)
                .twoFactorSecret(null)
                .twoFactorBackupCodes(null)
                .build();
    }

    /**
     * Change user role
     */
    public User changeRole(UserRole newRole) {
        if (newRole == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }

        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(newRole)
                .status(this.status)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(this.failedLoginAttempts)
                .lockedUntil(this.lockedUntil)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Activate user account
     */
    public User activate() {
        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(UserStatus.ACTIVE)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(0)
                .lockedUntil(null)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Deactivate user account
     */
    public User deactivate() {
        return User.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .email(this.email)
                .passwordHash(this.passwordHash)
                .firstName(this.firstName)
                .lastName(this.lastName)
                .role(this.role)
                .status(UserStatus.INACTIVE)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(this.lastLoginAt)
                .failedLoginAttempts(this.failedLoginAttempts)
                .lockedUntil(this.lockedUntil)
                .profilePictureUrl(this.profilePictureUrl)
                .twoFactorEnabled(this.twoFactorEnabled)
                .twoFactorSecret(this.twoFactorSecret)
                .twoFactorBackupCodes(this.twoFactorBackupCodes)
                .build();
    }

    /**
     * Check if user can login
     */
    public boolean canLogin() {
        if (!status.canLogin()) {
            return false;
        }

        // Check if account is locked
        if (lockedUntil != null && LocalDateTime.now().isBefore(lockedUntil)) {
            return false;
        }

        return true;
    }

    /**
     * Get full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Validation methods
    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    private static void validatePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be null or empty");
        }
    }

    private static void validateName(String name, String fieldName) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or empty");
        }
        if (name.length() < 2) {
            throw new IllegalArgumentException(fieldName + " must be at least 2 characters");
        }
        if (name.length() > 50) {
            throw new IllegalArgumentException(fieldName + " must not exceed 50 characters");
        }
    }
}

