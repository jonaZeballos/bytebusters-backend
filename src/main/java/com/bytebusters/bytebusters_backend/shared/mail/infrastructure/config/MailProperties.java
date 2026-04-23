package com.bytebusters.bytebusters_backend.shared.mail.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.mail")
public record MailProperties(
        String fromAddress,
        String fromName
) {
}
