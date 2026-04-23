package com.bytebusters.bytebusters_backend.user.domain.repository;

import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;
import com.bytebusters.bytebusters_backend.user.domain.model.User;

import java.util.Optional;

public interface UserRepository {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByAuthProviderAndProviderUserId(AuthProvider authProvider, String providerUserId);

    User save(User user);
}
