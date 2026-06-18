package com.reconiq.application.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record AIExplanationDTO(
        String cause,
        String explanation,
        String suggestedAction,
        Double confidence,
        LocalDateTime generatedAt
) {}