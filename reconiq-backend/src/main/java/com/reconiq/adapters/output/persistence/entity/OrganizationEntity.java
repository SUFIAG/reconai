package com.reconiq.adapters.output.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Organization JPA entity
 */
@Entity
@Table(name = "organizations", indexes = {
        @Index(name = "idx_org_code", columnList = "code", unique = true),
        @Index(name = "idx_org_active", columnList = "is_active")
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizationEntity {

    @Id
    @Column(name = "id", length = 36, nullable = false)
    private String id;

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    @Column(name = "industry", length = 50)
    private String industry;

    @Column(name = "country", length = 2)
    private String country;

    @Column(name = "timezone", length = 50)
    @Builder.Default
    private String timezone = "UTC";

    @Column(name = "contact_email", length = 255, nullable = false)
    private String contactEmail;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "max_users", nullable = false)
    @Builder.Default
    private Integer maxUsers = 10;

    @Column(name = "current_users", nullable = false)
    @Builder.Default
    private Integer currentUsers = 0;

    @Version
    @Column(name = "version")
    private Long version;
}

