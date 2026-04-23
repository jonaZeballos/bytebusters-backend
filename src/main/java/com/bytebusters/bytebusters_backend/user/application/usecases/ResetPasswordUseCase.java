package com.bytebusters.bytebusters_backend.user.application.usecases;

import com.bytebusters.bytebusters_backend.user.application.dto.ResetPasswordRequest;

public interface ResetPasswordUseCase {
    void resetPassword(ResetPasswordRequest request);
}
