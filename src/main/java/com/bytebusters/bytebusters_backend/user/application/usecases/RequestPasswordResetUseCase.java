package com.bytebusters.bytebusters_backend.user.application.usecases;

import com.bytebusters.bytebusters_backend.user.application.dto.ForgotPasswordRequest;

public interface RequestPasswordResetUseCase {
    void requestPasswordReset(ForgotPasswordRequest request);
}
