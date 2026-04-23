package com.bytebusters.bytebusters_backend.user.domain.repository;

import com.bytebusters.bytebusters_backend.user.domain.model.User;

public interface PasswordResetEmailSender {
    void sendPasswordResetCode(User user, String code);
}
