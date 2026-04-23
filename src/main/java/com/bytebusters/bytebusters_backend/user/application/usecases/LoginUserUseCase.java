package com.bytebusters.bytebusters_backend.user.application.usecases;

import com.bytebusters.bytebusters_backend.user.application.dto.AuthResponse;
import com.bytebusters.bytebusters_backend.user.application.dto.LoginRequest;

public interface LoginUserUseCase {
    AuthResponse login(LoginRequest request);
}
