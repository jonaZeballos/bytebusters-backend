package com.bytebusters.bytebusters_backend.user.domain.repository;

import com.bytebusters.bytebusters_backend.user.domain.model.User;

public interface WelcomeEmailSender {
    void sendWelcomeEmail(User user);
}
