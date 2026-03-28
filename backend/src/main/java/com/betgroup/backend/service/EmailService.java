package com.betgroup.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    @Async
    public void sendVerificationCode(String toEmail, String code, String lang) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(getSubject(lang));
            message.setText(getBody(code, lang));
            mailSender.send(message);
            log.info("Verification email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send verification email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send verification email");
        }
    }

    @Async
    public void sendPasswordResetCode(String toEmail, String code, String lang) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject(getPasswordResetSubject(lang));
            message.setText(getPasswordResetBody(code, lang));
            mailSender.send(message);
            log.info("Password reset email sent to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send password reset email");
        }
    }

    private String getSubject(String lang) {
        return switch (lang) {
            case "ru" -> "Код подтверждения WideVocab";
            case "de" -> "WideVocab Bestätigungscode";
            case "es" -> "Código de verificación WideVocab";
            case "it" -> "Codice di verifica WideVocab";
            case "pt" -> "Código de verificação WideVocab";
            default -> "WideVocab Verification Code";
        };
    }

    private String getBody(String code, String lang) {
        return switch (lang) {
            case "ru" -> "Ваш код подтверждения: " + code + "\n\nКод действителен 15 минут.";
            case "de" -> "Ihr Bestätigungscode: " + code + "\n\nDer Code ist 15 Minuten gültig.";
            case "es" -> "Tu código de verificación: " + code + "\n\nEl código es válido por 15 minutos.";
            case "it" -> "Il tuo codice di verifica: " + code + "\n\nIl codice è valido per 15 minuti.";
            case "pt" -> "Seu código de verificação: " + code + "\n\nO código é válido por 15 minutos.";
            default -> "Your verification code: " + code + "\n\nThe code is valid for 15 minutes.";
        };
    }

    private String getPasswordResetSubject(String lang) {
        return switch (lang) {
            case "ru" -> "Сброс пароля WideVocab";
            case "de" -> "WideVocab Passwort zurücksetzen";
            case "es" -> "Restablecer contraseña WideVocab";
            case "it" -> "Reset password WideVocab";
            case "pt" -> "Redefinir senha WideVocab";
            default -> "WideVocab Password Reset";
        };
    }

    private String getPasswordResetBody(String code, String lang) {
        return switch (lang) {
            case "ru" -> "Ваш код для сброса пароля: " + code + "\n\nКод действителен 15 минут.\nЕсли вы не запрашивали сброс пароля, проигнорируйте это письмо.";
            case "de" -> "Ihr Code zum Zurücksetzen des Passworts: " + code + "\n\nDer Code ist 15 Minuten gültig.\nWenn Sie kein Passwort-Reset angefordert haben, ignorieren Sie diese E-Mail.";
            case "es" -> "Tu código para restablecer la contraseña: " + code + "\n\nEl código es válido por 15 minutos.\nSi no solicitaste un restablecimiento de contraseña, ignora este correo.";
            case "it" -> "Il tuo codice per reimpostare la password: " + code + "\n\nIl codice è valido per 15 minuti.\nSe non hai richiesto un reset della password, ignora questa email.";
            case "pt" -> "Seu código para redefinir a senha: " + code + "\n\nO código é válido por 15 minutos.\nSe você não solicitou uma redefinição de senha, ignore este e-mail.";
            default -> "Your password reset code: " + code + "\n\nThe code is valid for 15 minutes.\nIf you did not request a password reset, please ignore this email.";
        };
    }
}
