package com.bytebusters.bytebusters_backend.user.infrastructure.ports.adapter;

import com.bytebusters.bytebusters_backend.shared.mail.infrastructure.config.MailProperties;
import com.bytebusters.bytebusters_backend.user.domain.model.User;
import com.bytebusters.bytebusters_backend.user.domain.repository.WelcomeEmailSender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@Component
public class SmtpWelcomeEmailSender implements WelcomeEmailSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmtpWelcomeEmailSender.class);

    private final JavaMailSender javaMailSender;
    private final MailProperties mailProperties;

    public SmtpWelcomeEmailSender(JavaMailSender javaMailSender, MailProperties mailProperties) {
        this.javaMailSender = javaMailSender;
        this.mailProperties = mailProperties;
    }

    @Override
    public void sendWelcomeEmail(User user) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setTo(user.email());
            helper.setSubject("Bienvenido a ByteBusters");
            helper.setText(buildWelcomeMessage(user), false);
            helper.setFrom(mailProperties.fromAddress(), mailProperties.fromName());

            javaMailSender.send(message);
        } catch (MailException | MessagingException | UnsupportedEncodingException exception) {
            LOGGER.warn("No se pudo enviar el correo de bienvenida a {}", user.email(), exception);
        }
    }

    private String buildWelcomeMessage(User user) {
        return """
                Hola %s,

                Bienvenido a ByteBusters. Tu registro fue realizado correctamente.

                Saludos,
                %s
                """.formatted(user.firstName(), mailProperties.fromName());
    }
}
