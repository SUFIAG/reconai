package com.reconiq.application.dto;

import lombok.Builder;

/**
 * Authentication response DTO
 */
@Builder
public record AuthResponse(
        String token,
        String refreshToken,
        String tokenType,
        Long expiresIn,
        UserDTO user
) {
    public static AuthResponse of(String token, String refreshToken, Long expiresInSeconds, UserDTO user) {
        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(expiresInSeconds)
                .user(user)
                .build();
    }
}

