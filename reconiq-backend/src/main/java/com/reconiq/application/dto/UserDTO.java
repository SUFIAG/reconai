package com.reconiq.application.dto;

import com.reconiq.domain.enums.UserRole;
import com.reconiq.domain.enums.UserStatus;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * User DTO for API responses
 */
@Builder
public record UserDTO(
        String id,
        String organizationId,
        String email,
        String firstName,
        String lastName,
        String fullName,
        UserRole role,
        UserStatus status,
        LocalDateTime createdAt,
        LocalDateTime lastLoginAt,
        String profilePictureUrl,
        Boolean twoFactorEnabled
) {}

