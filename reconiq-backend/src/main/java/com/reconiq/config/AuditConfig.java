package com.reconiq.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enable JPA Auditing for automatic createdAt/updatedAt tracking
 */
@Configuration
@EnableJpaAuditing
public class AuditConfig {
    // Automatic auditing enabled
}