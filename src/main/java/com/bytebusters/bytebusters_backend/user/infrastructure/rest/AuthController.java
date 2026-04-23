package com.bytebusters.bytebusters_backend.user.infrastructure.rest;

import com.bytebusters.bytebusters_backend.shared.api.ApiResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.AuthResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.ForgotPasswordRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.LoginRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.RegisterUserRequest;
import com.bytebusters.bytebusters_backend.user.application.dto.ResetPasswordRequest;
import com.bytebusters.bytebusters_backend.user.application.usecases.LoginUserUseCase;
import com.bytebusters.bytebusters_backend.user.application.usecases.RegisterUserUseCase;
import com.bytebusters.bytebusters_backend.user.application.usecases.RequestPasswordResetUseCase;
import com.bytebusters.bytebusters_backend.user.application.usecases.ResetPasswordUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final RequestPasswordResetUseCase requestPasswordResetUseCase;
    private final ResetPasswordUseCase resetPasswordUseCase;

    public AuthController(
            RegisterUserUseCase registerUserUseCase,
            LoginUserUseCase loginUserUseCase,
            RequestPasswordResetUseCase requestPasswordResetUseCase,
            ResetPasswordUseCase resetPasswordUseCase
    ) {
        this.registerUserUseCase = registerUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
        this.requestPasswordResetUseCase = requestPasswordResetUseCase;
        this.resetPasswordUseCase = resetPasswordUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterUserRequest request) {
        AuthResponse response = registerUserUseCase.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.ok(HttpStatus.CREATED.value(), "Usuario profesional registrado correctamente", response)
        );
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = loginUserUseCase.login(request);

        return ResponseEntity.ok(
                ApiResponse.ok(HttpStatus.OK.value(), "Inicio de sesion exitoso", response)
        );
    }

    @PostMapping("/password-recovery/request-code")
    public ResponseEntity<ApiResponse<Void>> requestPasswordReset(@Valid @RequestBody ForgotPasswordRequest request) {
        requestPasswordResetUseCase.requestPasswordReset(request);

        return ResponseEntity.ok(
                ApiResponse.ok(
                        HttpStatus.OK.value(),
                        "Si el correo existe, se envio un codigo de recuperacion",
                        null
                )
        );
    }

    @PostMapping("/password-recovery/reset")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        resetPasswordUseCase.resetPassword(request);

        return ResponseEntity.ok(
                ApiResponse.ok(
                        HttpStatus.OK.value(),
                        "Contrasena actualizada correctamente",
                        null
                )
        );
    }
}
