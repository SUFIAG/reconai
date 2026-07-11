package com.reconiq.application.dto;

import lombok.Builder;

/**
 * DTO for 2FA setup request
 */
@Builder
public record TwoFactorSetupDTO(
        String userId,
        String secret,
        String qrCodeUrl,
        String[] backupCodes
) {
}

