package com.reconiq.adapters.output.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Email Configuration JPA entity
 */
@Entity
@Table(name = "email_configuration", indexes = {
        @Index(name = "idx_email_config_organization", columnList = "organization_id")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailConfigurationEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "organization_id", length = 36, nullable = false)
    private String organizationId;

    @Column(name = "smtp_host", length = 255, nullable = false)
    private String smtpHost;

    @Column(name = "smtp_port", nullable = false)
    @Builder.Default
    private Integer smtpPort = 587;

    @Column(name = "smtp_username", length = 255, nullable = false)
    private String smtpUsername;

    @Column(name = "smtp_password", length = 500, nullable = false)
    private String smtpPassword;

    @Column(name = "sender_email", length = 255, nullable = false)
    private String senderEmail;

    @Column(name = "sender_name", length = 100, nullable = false)
    @Builder.Default
    private String senderName = "ReconIQ";

    @Column(name = "use_tls", nullable = false)
    @Builder.Default
    private Boolean useTls = true;

    @Column(name = "use_ssl", nullable = false)
    @Builder.Default
    private Boolean useSsl = false;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", length = 36)
    private String createdBy;

    @Column(name = "updated_by", length = 36)
    private String updatedBy;

    @Version
    @Column(name = "version")
    private Long version;
}

