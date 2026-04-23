package com.bytebusters.bytebusters_backend.user.domain.model;

import java.time.Instant;

public record User(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String passwordHash,
        AuthProvider authProvider,
        String providerUserId,
        UserType userType,
        String passwordResetCode,
        Instant passwordResetCodeExpiresAt
) {
    public User(
            Long id,
            String username,
            String email,
            String firstName,
            String lastName,
            String passwordHash,
            UserType userType
    ) {
        this(id, username, email, firstName, lastName, passwordHash, AuthProvider.LOCAL, null, userType, null, null);
    }

    public User(
            Long id,
            String username,
            String email,
            String firstName,
            String lastName,
            String passwordHash,
            UserType userType,
            String passwordResetCode,
            Instant passwordResetCodeExpiresAt
    ) {
        this(id, username, email, firstName, lastName, passwordHash, AuthProvider.LOCAL, null, userType, passwordResetCode, passwordResetCodeExpiresAt);
    }

    public User(
            Long id,
            String username,
            String email,
            String firstName,
            String lastName,
            String passwordHash,
            AuthProvider authProvider,
            String providerUserId,
            UserType userType
    ) {
        this(id, username, email, firstName, lastName, passwordHash, authProvider, providerUserId, userType, null, null);
    }
}
