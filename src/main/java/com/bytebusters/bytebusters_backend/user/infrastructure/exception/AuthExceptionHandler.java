package com.bytebusters.bytebusters_backend.user.infrastructure.exception;

import com.bytebusters.bytebusters_backend.shared.api.ApiResponse;
import com.bytebusters.bytebusters_backend.user.domain.exception.InvalidCredentialsException;
import com.bytebusters.bytebusters_backend.user.domain.exception.InvalidPasswordResetCodeException;
import com.bytebusters.bytebusters_backend.user.domain.exception.UserAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleUserAlreadyExists(UserAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                ApiResponse.error(
                        HttpStatus.CONFLICT.value(),
                        "No se pudo registrar el usuario",
                        List.of(exception.getMessage())
                )
        );
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidCredentials(InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ApiResponse.error(
                        HttpStatus.UNAUTHORIZED.value(),
                        exception.getMessage(),
                        List.of(exception.getMessage())
                )
        );
    }

    @ExceptionHandler(InvalidPasswordResetCodeException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidPasswordResetCode(InvalidPasswordResetCodeException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                ApiResponse.error(
                        HttpStatus.BAD_REQUEST.value(),
                        exception.getMessage(),
                        List.of(exception.getMessage())
                )
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException exception) {
        List<String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        return ResponseEntity.badRequest().body(
                ApiResponse.error(
                        HttpStatus.BAD_REQUEST.value(),
                        "La solicitud contiene datos invalidos",
                        errors
                )
        );
    }
}
