package com.bytebusters.bytebusters_backend.user.infrastructure.ports.adapter;

import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;
import com.bytebusters.bytebusters_backend.user.domain.model.User;
import com.bytebusters.bytebusters_backend.user.domain.repository.UserRepository;
import com.bytebusters.bytebusters_backend.user.infrastructure.ports.persistence.SpringDataUserRepository;
import com.bytebusters.bytebusters_backend.user.infrastructure.ports.persistence.UserJpaEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class JpaUserRepositoryAdapter implements UserRepository {

    private final SpringDataUserRepository springDataUserRepository;

    public JpaUserRepositoryAdapter(SpringDataUserRepository springDataUserRepository) {
        this.springDataUserRepository = springDataUserRepository;
    }

    @Override
    public boolean existsByUsername(String username) {
        return springDataUserRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return springDataUserRepository.existsByEmail(email);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return springDataUserRepository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return springDataUserRepository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public Optional<User> findByAuthProviderAndProviderUserId(AuthProvider authProvider, String providerUserId) {
        return springDataUserRepository.findByAuthProviderAndProviderUserId(authProvider, providerUserId).map(this::toDomain);
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.id());
        entity.setUsername(user.username());
        entity.setEmail(user.email());
        entity.setFirstName(user.firstName());
        entity.setLastName(user.lastName());
        entity.setPasswordHash(user.passwordHash());
        entity.setAuthProvider(user.authProvider());
        entity.setProviderUserId(user.providerUserId());
        entity.setPasswordResetCode(user.passwordResetCode());
        entity.setPasswordResetCodeExpiresAt(user.passwordResetCodeExpiresAt());
        entity.setUserType(user.userType());

        return toDomain(springDataUserRepository.save(entity));
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getPasswordHash(),
                entity.getAuthProvider() != null ? entity.getAuthProvider() : AuthProvider.LOCAL,
                entity.getProviderUserId(),
                entity.getUserType(),
                entity.getPasswordResetCode(),
                entity.getPasswordResetCodeExpiresAt()
        );
    }
}
