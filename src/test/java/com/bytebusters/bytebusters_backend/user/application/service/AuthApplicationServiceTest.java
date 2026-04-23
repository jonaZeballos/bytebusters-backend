package com.bytebusters.bytebusters_backend.user.application.service;

import com.bytebusters.bytebusters_backend.user.application.dto.AuthResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.ForgotPasswordRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.LoginRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.RegisterUserRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.ResetPasswordRequest;
import com.bytebusters.bytebusters_backend.user.application.security.TokenProvider;
import com.bytebusters.bytebusters_backend.user.domain.exception.InvalidCredentialsException;
import com.bytebusters.bytebusters_backend.user.domain.exception.InvalidPasswordResetCodeException;
import com.bytebusters.bytebusters_backend.user.domain.exception.UserAlreadyExistsException;
import com.bytebusters.bytebusters_backend.user.domain.model.User;
import com.bytebusters.bytebusters_backend.user.domain.model.UserType;
import com.bytebusters.bytebusters_backend.user.domain.repository.PasswordResetEmailSender;
import com.bytebusters.bytebusters_backend.user.domain.repository.UserRepository;
import com.bytebusters.bytebusters_backend.user.domain.repository.WelcomeEmailSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private WelcomeEmailSender welcomeEmailSender;

    @Mock
    private PasswordResetEmailSender passwordResetEmailSender;

    @InjectMocks
    private AuthApplicationService authApplicationService;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private RegisterUserRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterUserRequest(
                "Profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "Password123"
        );
    }

    @Test
    void shouldRegisterProfessionalUser() {
        when(userRepository.existsByUsername("profesional01")).thenReturn(false);
        when(userRepository.existsByEmail("profesional@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encoded-password");
        when(tokenProvider.generateToken(any(User.class))).thenReturn("jwt-token");
        when(tokenProvider.getExpirationMs()).thenReturn(3600000L);
        when(userRepository.save(any(User.class))).thenReturn(new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "encoded-password",
                UserType.PROFESIONAL
        ));

        AuthResponse response = authApplicationService.register(registerRequest);

        verify(userRepository).save(userCaptor.capture());
        User savedUser = userCaptor.getValue();

        assertEquals("REGISTER", response.action());
        assertEquals("jwt-token", response.token());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600000L, response.expiresIn());
        assertEquals(UserType.PROFESIONAL, response.user().userType());
        assertEquals("profesional01", savedUser.username());
        assertEquals("profesional@test.com", savedUser.email());
        assertEquals("encoded-password", savedUser.passwordHash());
        verify(welcomeEmailSender).sendWelcomeEmail(new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "encoded-password",
                UserType.PROFESIONAL
        ));
    }

    @Test
    void shouldFailWhenUsernameAlreadyExists() {
        when(userRepository.existsByUsername("profesional01")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authApplicationService.register(registerRequest));
    }

    @Test
    void shouldLoginWithEmail() {
        User user = new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "encoded-password",
                UserType.PROFESIONAL
        );

        when(userRepository.findByEmail("profesional@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encoded-password")).thenReturn(true);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");
        when(tokenProvider.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authApplicationService.login(new LoginRequest("profesional@test.com", "Password123"));

        assertEquals("LOGIN", response.action());
        assertEquals("jwt-token", response.token());
        assertEquals("profesional01", response.user().username());
        assertEquals(UserType.PROFESIONAL, response.user().userType());
    }

    @Test
    void shouldLoginWithUsername() {
        User user = new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "encoded-password",
                UserType.PROFESIONAL
        );

        when(userRepository.findByUsername("profesional01")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encoded-password")).thenReturn(true);
        when(tokenProvider.generateToken(user)).thenReturn("jwt-token");
        when(tokenProvider.getExpirationMs()).thenReturn(3600000L);

        AuthResponse response = authApplicationService.login(new LoginRequest("profesional01", "Password123"));

        assertEquals("LOGIN", response.action());
        assertEquals("jwt-token", response.token());
        assertEquals("profesional@test.com", response.user().email());
    }

    @Test
    void shouldFailWhenUserTypeIsNotProfessional() {
        User user = new User(
                1L,
                "admin01",
                "admin@test.com",
                "Admin",
                "Root",
                "encoded-password",
                UserType.ADMINISTRADOR
        );

        when(userRepository.findByUsername("admin01")).thenReturn(Optional.of(user));

        InvalidCredentialsException exception = assertThrows(
                InvalidCredentialsException.class,
                () -> authApplicationService.login(new LoginRequest("admin01", "Password123"))
        );

        assertTrue(exception.getMessage().contains("Credenciales invalidas"));
    }

    @Test
    void shouldRequestPasswordResetAndSendCode() {
        User user = new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "encoded-password",
                UserType.PROFESIONAL
        );

        when(userRepository.findByEmail("profesional@test.com")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authApplicationService.requestPasswordReset(new ForgotPasswordRequest("profesional@test.com"));

        verify(userRepository).save(userCaptor.capture());
        User updatedUser = userCaptor.getValue();

        assertEquals("profesional@test.com", updatedUser.email());
        assertTrue(updatedUser.passwordResetCode().matches("\\d{6}"));
        assertTrue(updatedUser.passwordResetCodeExpiresAt() != null);
        verify(passwordResetEmailSender).sendPasswordResetCode(eq(updatedUser), eq(updatedUser.passwordResetCode()));
    }

    @Test
    void shouldResetPasswordWithValidCode() {
        User user = new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "old-password",
                UserType.PROFESIONAL,
                "123456",
                java.time.Instant.now().plusSeconds(300)
        );

        when(userRepository.findByEmail("profesional@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("NewPassword123")).thenReturn("new-encoded-password");

        authApplicationService.resetPassword(new ResetPasswordRequest("profesional@test.com", "123456", "NewPassword123"));

        verify(userRepository).save(userCaptor.capture());
        User updatedUser = userCaptor.getValue();

        assertEquals("new-encoded-password", updatedUser.passwordHash());
        assertEquals(null, updatedUser.passwordResetCode());
        assertEquals(null, updatedUser.passwordResetCodeExpiresAt());
    }

    @Test
    void shouldFailResetPasswordWhenCodeIsInvalid() {
        User user = new User(
                1L,
                "profesional01",
                "profesional@test.com",
                "Jona",
                "Zeballos",
                "old-password",
                UserType.PROFESIONAL,
                "123456",
                java.time.Instant.now().plusSeconds(300)
        );

        when(userRepository.findByEmail("profesional@test.com")).thenReturn(Optional.of(user));

        InvalidPasswordResetCodeException exception = assertThrows(
                InvalidPasswordResetCodeException.class,
                () -> authApplicationService.resetPassword(
                        new ResetPasswordRequest("profesional@test.com", "000000", "NewPassword123")
                )
        );

        assertTrue(exception.getMessage().contains("Codigo de recuperacion invalido o expirado"));
    }
}
