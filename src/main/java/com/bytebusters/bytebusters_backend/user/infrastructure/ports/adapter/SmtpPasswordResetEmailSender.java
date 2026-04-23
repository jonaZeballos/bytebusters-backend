package com.bytebusters.bytebusters_backend.user.infrastructure.ports.adapter;

import com.bytebusters.bytebusters_backend.shared.mail.infrastructure.config.MailProperties;
import com.bytebusters.bytebusters_backend.user.domain.model.User;
import com.bytebusters.bytebusters_backend.user.domain.repository.PasswordResetEmailSender;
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
public class SmtpPasswordResetEmailSender implements PasswordResetEmailSender {

    private static final Logger LOGGER = LoggerFactory.getLogger(SmtpPasswordResetEmailSender.class);

    private final JavaMailSender javaMailSender;
    private final MailProperties mailProperties;

    public SmtpPasswordResetEmailSender(JavaMailSender javaMailSender, MailProperties mailProperties) {
        this.javaMailSender = javaMailSender;
        this.mailProperties = mailProperties;
    }

    @Override
    public void sendPasswordResetCode(User user, String code) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setTo(user.email());
            helper.setSubject("Codigo de recuperacion de ByteBusters");
            helper.setText(buildPasswordResetMessage(user, code), false);
            helper.setFrom(mailProperties.fromAddress(), mailProperties.fromName());

            javaMailSender.send(message);
        } catch (MailException | MessagingException | UnsupportedEncodingException exception) {
            LOGGER.warn("No se pudo enviar el codigo de recuperacion a {}", user.email(), exception);
        }
    }

    private String buildPasswordResetMessage(User user, String code) {
        return """
                Hola %s,

                Tu codigo de recuperacion de ByteBusters es: %s

                Este codigo vence en 15 minutos.
                Si no solicitaste este cambio, ignora este correo.

                Saludos,
                %s
                """.formatted(user.firstName(), code, mailProperties.fromName());
    }
}
