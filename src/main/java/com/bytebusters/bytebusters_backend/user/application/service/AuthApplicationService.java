package com.bytebusters.bytebusters_backend.user.application.service;

import com.bytebusters.bytebusters_backend.user.application.dto.AuthResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.AuthUserResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.ForgotPasswordRequest;
import com.bytebusters.bytebusters_backend.user.application.security.TokenProvider;
import com.bytebusters.bytebusters_backend.user.application.dto.LoginRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.RegisterUserRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.ResetPasswordRequest;
import com.bytebusters.bytebusters_backend.user.application.usecases.LoginUserUseCase;
import com.bytebusters.bytebusters_backend.user.application.usecases.RegisterUserUseCase;
import com.bytebusters.bytebusters_backend.user.application.usecases.RequestPasswordResetUseCase;
import com.bytebusters.bytebusters_backend.user.application.usecases.ResetPasswordUseCase;
import com.bytebusters.bytebusters_backend.user.domain.exception.InvalidCredentialsException;
import com.bytebusters.bytebusters_backend.user.domain.exception.InvalidPasswordResetCodeException;
import com.bytebusters.bytebusters_backend.user.domain.exception.UserAlreadyExistsException;
import com.bytebusters.bytebusters_backend.user.domain.model.AuthProvider;
import com.bytebusters.bytebusters_backend.user.domain.model.User;
import com.bytebusters.bytebusters_backend.user.domain.model.UserType;
import com.bytebusters.bytebusters_backend.user.domain.repository.PasswordResetEmailSender;
import com.bytebusters.bytebusters_backend.user.domain.repository.UserRepository;
import com.bytebusters.bytebusters_backend.user.domain.repository.WelcomeEmailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class AuthApplicationService implements RegisterUserUseCase, LoginUserUseCase, RequestPasswordResetUseCase, ResetPasswordUseCase {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final long PASSWORD_RESET_EXPIRATION_MINUTES = 15L;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;
    private final WelcomeEmailSender welcomeEmailSender;
    private final PasswordResetEmailSender passwordResetEmailSender;

    public AuthApplicationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TokenProvider tokenProvider,
            WelcomeEmailSender welcomeEmailSender,
            PasswordResetEmailSender passwordResetEmailSender
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.welcomeEmailSender = welcomeEmailSender;
        this.passwordResetEmailSender = passwordResetEmailSender;
    }

    @Override
    public AuthResponse register(RegisterUserRequest request) {
        String normalizedUsername = normalizeUsername(request.username());
        String normalizedEmail = normalizeEmail(request.email());

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new UserAlreadyExistsException("El nombre de usuario ya esta registrado");
        }

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new UserAlreadyExistsException("El correo ya esta registrado");
        }

        User savedUser = userRepository.save(new User(
                null,
                normalizedUsername,
                normalizedEmail,
                normalizeName(request.firstName()),
                normalizeName(request.lastName()),
                passwordEncoder.encode(request.password()),
                AuthProvider.LOCAL,
                null,
                UserType.PROFESIONAL
        ));

        welcomeEmailSender.sendWelcomeEmail(savedUser);

        return buildAuthResponse("REGISTER", savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedValue = request.usernameOrEmail().trim();

        User user = isEmail(normalizedValue)
                ? userRepository.findByEmail(normalizeEmail(normalizedValue))
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales invalidas"))
                : userRepository.findByUsername(normalizeUsername(normalizedValue))
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales invalidas"));

        if (user.userType() != UserType.PROFESIONAL) {
            throw new InvalidCredentialsException("Credenciales invalidas");
        }

        if (user.authProvider() != null && user.authProvider() != AuthProvider.LOCAL) {
            throw new InvalidCredentialsException("Esta cuenta utiliza inicio de sesion con Google");
        }

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new InvalidCredentialsException("Credenciales invalidas");
        }

        return buildAuthResponse("LOGIN", user);
    }

    @Override
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());

        userRepository.findByEmail(normalizedEmail).ifPresent(user -> {
            String code = generatePasswordResetCode();
            User userWithResetCode = new User(
                    user.id(),
                    user.username(),
                    user.email(),
                    user.firstName(),
                    user.lastName(),
                    user.passwordHash(),
                    user.authProvider(),
                    user.providerUserId(),
                    user.userType(),
                    code,
                    Instant.now().plus(PASSWORD_RESET_EXPIRATION_MINUTES, ChronoUnit.MINUTES)
            );

            userRepository.save(userWithResetCode);
            passwordResetEmailSender.sendPasswordResetCode(userWithResetCode, code);
        });
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new InvalidPasswordResetCodeException("Codigo de recuperacion invalido o expirado"));

        if (user.passwordResetCode() == null
                || user.passwordResetCodeExpiresAt() == null
                || !user.passwordResetCode().equals(request.code())
                || user.passwordResetCodeExpiresAt().isBefore(Instant.now())) {
            throw new InvalidPasswordResetCodeException("Codigo de recuperacion invalido o expirado");
        }

        userRepository.save(new User(
                user.id(),
                user.username(),
                user.email(),
                user.firstName(),
                user.lastName(),
                passwordEncoder.encode(request.newPassword()),
                user.authProvider(),
                user.providerUserId(),
                user.userType(),
                null,
                null
        ));
    }

    public AuthResponse loginWithGoogle(String providerUserId, String email, String firstName, String lastName) {
        return loginWithOAuth(AuthProvider.GOOGLE, providerUserId, email, firstName, lastName);
    }

    public AuthResponse loginWithGithub(String providerUserId, String email, String firstName, String lastName) {
        return loginWithOAuth(AuthProvider.GITHUB, providerUserId, email, firstName, lastName);
    }

    public AuthResponse loginWithOAuth(
            AuthProvider authProvider,
            String providerUserId,
            String email,
            String firstName,
            String lastName
    ) {
        String normalizedEmail = normalizeEmail(email);

        User user = userRepository.findByAuthProviderAndProviderUserId(authProvider, providerUserId)
                .or(() -> userRepository.findByEmail(normalizedEmail).map(existingUser -> {
                    if (existingUser.authProvider() == AuthProvider.LOCAL || existingUser.authProvider() == null) {
                        User linkedUser = new User(
                                existingUser.id(),
                                existingUser.username(),
                                existingUser.email(),
                                existingUser.firstName(),
                                existingUser.lastName(),
                                existingUser.passwordHash(),
                                authProvider,
                                providerUserId,
                                existingUser.userType(),
                                existingUser.passwordResetCode(),
                                existingUser.passwordResetCodeExpiresAt()
                        );
                        return userRepository.save(linkedUser);
                    }
                    return existingUser;
                }))
                .orElseGet(() -> registerOAuthUser(authProvider, providerUserId, normalizedEmail, firstName, lastName));

        return buildAuthResponse("LOGIN", user);
    }

    private AuthResponse buildAuthResponse(String action, User user) {
        return new AuthResponse(
                action,
                tokenProvider.generateToken(user),
                "Bearer",
                tokenProvider.getExpirationMs(),
                toAuthUserResponse(user)
        );
    }

    private AuthUserResponse toAuthUserResponse(User user) {
        return new AuthUserResponse(
                user.id(),
                user.username(),
                user.email(),
                user.firstName(),
                user.lastName(),
                user.userType()
        );
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeName(String value) {
        return value.trim();
    }

    private boolean isEmail(String value) {
        return value.contains("@");
    }

    private String generatePasswordResetCode() {
        return String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
    }

    private User registerOAuthUser(
            AuthProvider authProvider,
            String providerUserId,
            String email,
            String firstName,
            String lastName
    ) {
        String normalizedFirstName = normalizeOAuthName(firstName, authProvider == AuthProvider.GITHUB ? "GitHub" : "Google");
        String normalizedLastName = normalizeOAuthName(lastName, "User");
        String username = generateUniqueUsername(email, normalizedFirstName, normalizedLastName);

        User user = userRepository.save(new User(
                null,
                username,
                email,
                normalizedFirstName,
                normalizedLastName,
                passwordEncoder.encode(UUID.randomUUID().toString()),
                authProvider,
                providerUserId,
                UserType.PROFESIONAL
        ));

        welcomeEmailSender.sendWelcomeEmail(user);
        return user;
    }

    private String generateUniqueUsername(String email, String firstName, String lastName) {
        String emailBase = email.substring(0, email.indexOf('@'));
        String baseUsername = normalizeUsername(
                emailBase.isBlank() ? firstName + "." + lastName : emailBase
        ).replaceAll("[^a-z0-9._]", "");

        if (baseUsername.isBlank()) {
            baseUsername = "user";
        }

        String candidate = baseUsername;
        int suffix = 1;
        while (userRepository.existsByUsername(candidate)) {
            candidate = baseUsername + suffix++;
        }
        return candidate;
    }

    private String normalizeOAuthName(String value, String fallback) {
        if (value == null || value.trim().isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
