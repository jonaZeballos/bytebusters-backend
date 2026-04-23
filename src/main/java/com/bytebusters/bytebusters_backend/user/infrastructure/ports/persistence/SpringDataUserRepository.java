package com.bytebusters.bytebusters_backend.user.infrastructure.ports.persistence;

import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, Long> {
    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<UserJpaEntity> findByEmail(String email);

    Optional<UserJpaEntity> findByUsername(String username);

    Optional<UserJpaEntity> findByAuthProviderAndProviderUserId(AuthProvider authProvider, String providerUserId);
}
