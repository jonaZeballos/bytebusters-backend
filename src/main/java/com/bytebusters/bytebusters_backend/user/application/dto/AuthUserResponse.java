package com.bytebusters.bytebusters_backend.user.application.dto;

import com.bytebusters.bytebusters_backend.user.domain.model.UserType;

public record AuthUserResponse(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        UserType userType
) {
}
