package com.betgroup.backend.service;

import com.betgroup.backend.entities.User;
import com.betgroup.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private static final int CODE_EXPIRY_MINUTES = 15;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final EmailService emailService;

    public void sendVerificationCode(User user) {
        String code = generateCode();
        user.setVerificationCode(code);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES));
        userRepository.save(user);
        emailService.sendVerificationCode(user.getEmail(), code, user.getLanguage());
    }

    public boolean verifyCode(User user, String code) {
        if (user.getVerificationCode() == null || user.getVerificationCodeExpiresAt() == null) {
            return false;
        }
        if (LocalDateTime.now().isAfter(user.getVerificationCodeExpiresAt())) {
            return false;
        }
        return user.getVerificationCode().equals(code);
    }

    public void markAsVerified(User user) {
        user.setEmailVerified(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);
    }

    public void sendPasswordResetCode(User user) {
        String code = generateCode();
        user.setVerificationCode(code);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRY_MINUTES));
        userRepository.save(user);
        emailService.sendPasswordResetCode(user.getEmail(), code, user.getLanguage());
    }

    public void clearCode(User user) {
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);
    }

    private String generateCode() {
        int number = RANDOM.nextInt(900000) + 100000; // 100000–999999
        return String.valueOf(number);
    }
}
