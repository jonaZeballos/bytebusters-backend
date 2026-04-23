package com.bytebusters.bytebusters_backend.user.infrastructure.security;

import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;

public record OAuth2UserProfile(
        AuthProvider authProvider,
        String providerUserId,
        String email,
        String firstName,
        String lastName
) {
}
