package com.reconiq.application.dto;

import lombok.Builder;

/**
 * DTO for Email Configuration
 */
@Builder
public record EmailConfigurationDTO(
        String id,
        String organizationId,
        String smtpHost,
        Integer smtpPort,
        String smtpUsername,
        String senderEmail,
        String senderName,
        Boolean useTls,
        Boolean useSsl,
        Boolean isActive
) {
}

