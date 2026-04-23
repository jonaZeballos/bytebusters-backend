package com.bytebusters.bytebusters_backend.user.application.usecases;

import com.bytebusters.bytebusters_backend.user.application.dto.AuthResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.RegisterUserRequest;

public interface RegisterUserUseCase {
    AuthResponse register(RegisterUserRequest request);
}
