package com.reconiq.domain.model.email;

import com.reconiq.domain.valueobject.OrganizationId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * Email Configuration domain aggregate
 * Represents SMTP configuration for an organization
 */
@Getter
@Builder
public class EmailConfiguration {
    private final String id;
    private final OrganizationId organizationId;
    private final String smtpHost;
    private final Integer smtpPort;
    private final String smtpUsername;
    private final String smtpPassword;
    private final String senderEmail;
    private final String senderName;
    private final Boolean useTls;
    private final Boolean useSsl;
    private final Boolean isActive;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final String createdBy;
    private final String updatedBy;

    /**
     * Factory method to create new email configuration
     */
    public static EmailConfiguration create(
            OrganizationId organizationId,
            String smtpHost,
            Integer smtpPort,
            String smtpUsername,
            String smtpPassword,
            String senderEmail,
            String senderName,
            Boolean useTls,
            Boolean useSsl,
            String createdBy
    ) {
        validateSmtpHost(smtpHost);
        validateSmtpPort(smtpPort);
        validateEmail(senderEmail);

        return EmailConfiguration.builder()
                .id(java.util.UUID.randomUUID().toString())
                .organizationId(organizationId)
                .smtpHost(smtpHost.trim())
                .smtpPort(smtpPort)
                .smtpUsername(smtpUsername != null ? smtpUsername.trim() : null)
                .smtpPassword(smtpPassword)
                .senderEmail(senderEmail.toLowerCase().trim())
                .senderName(senderName != null ? senderName.trim() : "ReconIQ")
                .useTls(useTls != null ? useTls : true)
                .useSsl(useSsl != null ? useSsl : false)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .build();
    }

    /**
     * Factory method to reconstitute from persistence
     */
    public static EmailConfiguration reconstitute(
            String id,
            OrganizationId organizationId,
            String smtpHost,
            Integer smtpPort,
            String smtpUsername,
            String smtpPassword,
            String senderEmail,
            String senderName,
            Boolean useTls,
            Boolean useSsl,
            Boolean isActive,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            String createdBy,
            String updatedBy
    ) {
        return EmailConfiguration.builder()
                .id(id)
                .organizationId(organizationId)
                .smtpHost(smtpHost)
                .smtpPort(smtpPort)
                .smtpUsername(smtpUsername)
                .smtpPassword(smtpPassword)
                .senderEmail(senderEmail)
                .senderName(senderName)
                .useTls(useTls)
                .useSsl(useSsl)
                .isActive(isActive)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .createdBy(createdBy)
                .updatedBy(updatedBy)
                .build();
    }

    /**
     * Update configuration
     */
    public EmailConfiguration update(
            String smtpHost,
            Integer smtpPort,
            String smtpUsername,
            String smtpPassword,
            String senderEmail,
            String senderName,
            Boolean useTls,
            Boolean useSsl,
            String updatedBy
    ) {
        validateSmtpHost(smtpHost);
        validateSmtpPort(smtpPort);
        validateEmail(senderEmail);

        return EmailConfiguration.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .smtpHost(smtpHost.trim())
                .smtpPort(smtpPort)
                .smtpUsername(smtpUsername != null ? smtpUsername.trim() : null)
                .smtpPassword(smtpPassword != null ? smtpPassword : this.smtpPassword)
                .senderEmail(senderEmail.toLowerCase().trim())
                .senderName(senderName != null ? senderName.trim() : "ReconIQ")
                .useTls(useTls != null ? useTls : true)
                .useSsl(useSsl != null ? useSsl : false)
                .isActive(this.isActive)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .createdBy(this.createdBy)
                .updatedBy(updatedBy)
                .build();
    }

    /**
     * Activate configuration
     */
    public EmailConfiguration activate() {
        return EmailConfiguration.builder()
                .id(this.id)
                .organizationId(this.organizationId)
                .smtpHost(this.smtpHost)
                .smtpPort(this.smtpPort)
                .smtpUsername(this.smtpUsername)
                .smtpPassword(this.smtpPassword)
                .senderEmail(this.senderEmail)
                .senderName(this.senderName)
                .useTls(this.useTls)
                .useSsl(this.useSsl)
                .isActive(true)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .createdBy(this.createdBy)
                .updatedBy(this.updatedBy)
                .build();
    }

    // Validation methods
    private static void validateSmtpHost(String smtpHost) {
        if (smtpHost == null || smtpHost.isBlank()) {
            throw new IllegalArgumentException("SMTP host cannot be null or empty");
        }
    }

    private static void validateSmtpPort(Integer smtpPort) {
        if (smtpPort == null || smtpPort < 1 || smtpPort > 65535) {
            throw new IllegalArgumentException("SMTP port must be between 1 and 65535");
        }
    }

    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
}

