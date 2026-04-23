package com.bytebusters.bytebusters_backend.user.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "El usuario o correo es obligatorio")
        @Size(max = 120, message = "El usuario o correo no puede superar los 120 caracteres")
        String usernameOrEmail,
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(max = 255, message = "La contrasena no puede superar los 255 caracteres")
        String password
) {
}
