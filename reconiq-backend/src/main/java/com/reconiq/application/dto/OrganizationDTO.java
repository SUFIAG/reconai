package com.reconiq.application.dto;

import lombok.Builder;

import java.time.LocalDateTime;

/**
 * Organization DTO for API responses
 */
@Builder
public record OrganizationDTO(
        String id,
        String name,
        String code,
        String industry,
        String country,
        String timezone,
        String contactEmail,
        Boolean isActive,
        LocalDateTime createdAt,
        Integer maxUsers,
        Integer currentUsers
) {}

