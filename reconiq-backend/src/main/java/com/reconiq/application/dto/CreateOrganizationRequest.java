package com.reconiq.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Create organization request DTO
 */
public record CreateOrganizationRequest(
        @NotBlank(message = "Organization name is required")
        @Size(min = 2, max = 100, message = "Organization name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Organization code is required")
        @Size(min = 2, max = 20, message = "Organization code must be between 2 and 20 characters")
        String code,

        String industry,

        String country,

        String timezone,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Invalid email format")
        String contactEmail,

        Integer maxUsers
) {}

