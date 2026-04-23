package com.bytebusters.bytebusters_backend.user.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        @Size(max = 120, message = "El correo no puede superar los 120 caracteres")
        String email,
        @NotBlank(message = "El codigo es obligatorio")
        @Pattern(regexp = "\\d{6}", message = "El codigo debe tener 6 digitos")
        String code,
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 255, message = "La contrasena debe tener entre 8 y 255 caracteres")
        String newPassword
) {
}
