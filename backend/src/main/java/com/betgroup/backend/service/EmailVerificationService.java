package com.betgroup.backend.service;

import com.betgroup.backend.entities.User;
import com.betgroup.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Сервис верификации email пользователей.
 * Генерирует и проверяет коды подтверждения, управляет статусом верификации.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {

    private static final int CODE_EXPIRY_MINUTES = 15;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final EmailService emailService;

    /**
     * Генерирует и отправляет код верификации email пользователю.
     *
     * @param user пользователь, которому отправляется код
     */
    public void sendVerificationCode(User user) {
        String code = generateCode();
        user.setVerificationCode(code);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES));
        userRepository.save(user);
        emailService.sendVerificationCode(user.getEmail(), code, user.getNativeLanguage());
        log.info("Код верификации отправлен пользователю id: {}", user.getId());
    }

    /**
     * Проверяет код верификации пользователя.
     *
     * @param user пользователь
     * @param code код для проверки
     * @return true если код корректен и не просрочен, иначе false
     */
    public boolean verifyCode(User user, String code) {
        if (user.getVerificationCode() == null || user.getVerificationCodeExpiresAt() == null) {
            log.warn("Код верификации отсутствует для пользователя id: {}", user.getId());
            return false;
        }
        if (LocalDateTime.now().isAfter(user.getVerificationCodeExpiresAt())) {
            log.warn("Код верификации просрочен для пользователя id: {}", user.getId());
            return false;
        }
        return user.getVerificationCode().equals(code);
    }

    /**
     * Отмечает email пользователя как подтверждённый и очищает код верификации.
     *
     * @param user пользователь для отметки
     */
    public void markAsVerified(User user) {
        user.setEmailVerified(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);
        log.info("Email подтверждён для пользователя id: {}", user.getId());
    }

    /**
     * Генерирует и отправляет код для сброса пароля.
     *
     * @param user пользователь, запросивший сброс пароля
     */
    public void sendPasswordResetCode(User user) {
        String code = generateCode();
        user.setVerificationCode(code);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES));
        userRepository.save(user);
        emailService.sendPasswordResetCode(user.getEmail(), code, user.getNativeLanguage());
        log.info("Код сброса пароля отправлен пользователю id: {}", user.getId());
    }

    /**
     * Очищает код верификации у пользователя.
     *
     * @param user пользователь
     */
    public void clearCode(User user) {
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);
        log.debug("Код верификации очищен для пользователя id: {}", user.getId());
    }

    private String generateCode() {
        int number = RANDOM.nextInt(900000) + 100000; // 100000–999999
        return String.valueOf(number);
    }
}
