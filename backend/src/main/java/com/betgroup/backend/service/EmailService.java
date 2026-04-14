package com.betgroup.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Сервис отправки email-сообщений.
 * Обеспечивает асинхронную отправку писем с кодами верификации и сброса пароля.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final MessageSource messageSource;

    @Value("${spring.mail.username}")
    private String fromAddress;

    /**
     * Асинхронно отправляет письмо с кодом верификации email.
     *
     * @param toEmail адрес получателя
     * @param code    код подтверждения
     * @param lang    код языка для локализации письма
     */
    @Async
    public void sendVerificationCode(String toEmail, String code, String lang) {
        Locale locale = resolveLocale(lang);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(messageSource.getMessage("email.verification.subject", null, locale));
            message.setText(messageSource.getMessage("email.verification.body", new Object[]{code}, locale));
            mailSender.send(message);
            log.info("Письмо с кодом верификации отправлено на {}", toEmail);
        } catch (Exception e) {
            log.error("Ошибка отправки письма с кодом верификации на {}", toEmail, e);
            throw new RuntimeException("Failed to send verification email");
        }
    }

    /**
     * Асинхронно отправляет письмо с кодом для сброса пароля.
     *
     * @param toEmail адрес получателя
     * @param code    код сброса пароля
     * @param lang    код языка для локализации письма
     */
    @Async
    public void sendPasswordResetCode(String toEmail, String code, String lang) {
        Locale locale = resolveLocale(lang);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(messageSource.getMessage("email.password_reset.subject", null, locale));
            message.setText(messageSource.getMessage("email.password_reset.body", new Object[]{code}, locale));
            mailSender.send(message);
            log.info("Письмо со сбросом пароля отправлено на {}", toEmail);
        } catch (Exception e) {
            log.error("Ошибка отправки письма со сбросом пароля на {}", toEmail, e);
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    private Locale resolveLocale(String lang) {
        return Locale.forLanguageTag(lang != null ? lang : "en");
    }
}
