package com.bytebusters.bytebusters_backend.user.application.dto;

public record AuthResponse(
        String action,
        String token,
        String tokenType,
        long expiresIn,
        AuthUserResponse user
) {
}
