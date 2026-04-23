package com.bytebusters.bytebusters_backend.user.application.security;

import com.bytebusters.bytebusters_backend.user.domain.model.User;

public interface TokenProvider {
    String generateToken(User user);

    long getExpirationMs();
}
