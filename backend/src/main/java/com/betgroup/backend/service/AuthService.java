package com.betgroup.backend.service;

import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.ForgotPasswordRequest;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.ResetPasswordRequest;
import com.betgroup.backend.dtos.VerifyCodeRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.security.CustomUserDetailsService;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.LocaleResolver;

import java.util.Locale;

/**
 * Сервис аутентификации и управления учётными записями.
 * Обрабатывает регистрацию, вход, верификацию email и сброс пароля.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserService userService;
    private final MessageSource messageSource;
    private final AuthenticationManager authManager;
    private final SecurityContextRepository securityContextRepository;
    private final LocaleResolver localeResolver;
    private final AuthValidationService authValidationService;
    private final EmailVerificationService emailVerificationService;
    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final MeterRegistry meterRegistry;

    /**
     * Регистрирует нового пользователя, валидирует данные и отправляет код подтверждения на email.
     *
     * @param req      данные для регистрации (email, пароль, язык)
     * @param request  HTTP-запрос
     * @param response HTTP-ответ
     * @return ответ с результатом регистрации
     */
    @Transactional
    public ResponseEntity<OkApiResponse> register(AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        applyRequestLocale(req.getLanguage(), request, response);
        authValidationService.validateEmail(req.getEmail());
        authValidationService.validatePassword(req.getPassword());
        authValidationService.validateNativeLanguage(req.getLanguage());

        User user = userService.createNewUser(req);
        emailVerificationService.sendVerificationCode(user);

        log.info("Пользователь зарегистрирован, id: {}", user.getId());

        meterRegistry.counter("widevocab.auth.register").increment();
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Подтверждает код верификации и создаёт сессию для пользователя.
     *
     * @param req      запрос с email и кодом подтверждения
     * @param request  HTTP-запрос
     * @param response HTTP-ответ
     * @return ответ с результатом верификации
     */
    @Transactional
    public ResponseEntity<OkApiResponse> verifyCode(VerifyCodeRequest req, HttpServletRequest request, HttpServletResponse response) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            log.warn("Верификация: пользователь не найден по email");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.user.not.found", null, locale)));
        }

        if (!emailVerificationService.verifyCode(user, req.getCode())) {
            log.warn("Неверный код верификации для пользователя id: {}", user.getId());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.invalid", null, locale)));
        }

        emailVerificationService.markAsVerified(user);
        meterRegistry.counter("widevocab.auth.email_verified").increment();
        log.info("Email подтверждён для пользователя id: {}", user.getId());
        return createVerifiedSession(user.getEmail(), request, response, locale);
    }

    /**
     * Повторно отправляет код подтверждения на email пользователя.
     *
     * @param req запрос с email и языком
     * @return ответ с результатом повторной отправки
     */
    public ResponseEntity<OkApiResponse> resendCode(VerifyCodeRequest req) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            log.warn("Повторная отправка кода: пользователь не найден по email");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.user.not.found", null, locale)));
        }

        emailVerificationService.sendVerificationCode(user);
        log.info("Код верификации повторно отправлен пользователю id: {}", user.getId());
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Выполняет аутентификацию пользователя по email и паролю, создаёт сессию.
     *
     * @param req      данные для входа (email, пароль, язык)
     * @param request  HTTP-запрос
     * @param response HTTP-ответ
     * @return ответ с результатом аутентификации
     */
    public ResponseEntity<OkApiResponse> login(AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        applyRequestLocale(req.getLanguage(), request, response);
        authValidationService.validateNativeLanguage(req.getLanguage());

        Locale locale = Locale.forLanguageTag(req.getLanguage());

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            log.warn("Неудачная попытка входа: пользователь не найден по email");
            meterRegistry.counter("widevocab.auth.login", "status", "failed").increment();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.failed", null, locale)));
        }

        if (!user.isEmailVerified()) {
            log.warn("Попытка входа без подтверждённого email, пользователь id: {}", user.getId());
            meterRegistry.counter("widevocab.auth.login", "status", "unverified").increment();
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.required", null, locale)));
        }

        try {
            UsernamePasswordAuthenticationToken token =
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword());
            Authentication auth = authManager.authenticate(token);

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(auth);
            SecurityContextHolder.setContext(context);

            request.getSession(true);
            securityContextRepository.saveContext(context, request, response);
            localeResolver.setLocale(request, response, locale);

            log.info("Пользователь id: {} успешно вошёл в систему", user.getId());
            meterRegistry.counter("widevocab.auth.login", "status", "ok").increment();
            return ResponseEntity.ok(new OkApiResponse());
        } catch (AuthenticationException ex) {
            log.warn("Неудачная попытка входа для пользователя id: {}", user.getId());
            meterRegistry.counter("widevocab.auth.login", "status", "failed").increment();
            OkApiResponse errorResponse = new OkApiResponse(false,
                    messageSource.getMessage("error.auth.failed", null, locale));
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    /**
     * Инициирует процедуру сброса пароля, отправляя код на email.
     *
     * @param req запрос с email и языком
     * @return ответ с результатом операции
     */
    public ResponseEntity<OkApiResponse> forgotPassword(ForgotPasswordRequest req) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            log.info("Запрос сброса пароля для несуществующего email");
            // Не раскрываем факт отсутствия пользователя — возвращаем успех
            return ResponseEntity.ok(new OkApiResponse());
        }

        if (!user.isEmailVerified()) {
            log.warn("Запрос сброса пароля для неверифицированного пользователя id: {}", user.getId());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.required", null, locale)));
        }

        emailVerificationService.sendPasswordResetCode(user);
        log.info("Код сброса пароля отправлен пользователю id: {}", user.getId());
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Сбрасывает пароль пользователя по коду подтверждения.
     *
     * @param req запрос с email, кодом и новым паролем
     * @return ответ с результатом смены пароля
     */
    @Transactional
    public ResponseEntity<OkApiResponse> resetPassword(ResetPasswordRequest req) {
        Locale locale = Locale.forLanguageTag(req.getLanguage() != null ? req.getLanguage() : "en");

        User user;
        try {
            user = userService.findUserByEmail(req.getEmail());
        } catch (UsernameNotFoundException ex) {
            log.warn("Сброс пароля: пользователь не найден по email");
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.auth.user.not.found", null, locale)));
        }

        if (!emailVerificationService.verifyCode(user, req.getCode())) {
            log.warn("Неверный код при сбросе пароля для пользователя id: {}", user.getId());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new OkApiResponse(false, messageSource.getMessage("error.verification.invalid", null, locale)));
        }

        authValidationService.validatePassword(req.getNewPassword());

        // Сначала мутируем объект, потом clearCode сохранит всё за один save
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        emailVerificationService.clearCode(user);

        log.info("Пароль успешно сброшен для пользователя id: {}", user.getId());
        return ResponseEntity.ok(new OkApiResponse());
    }

    private ResponseEntity<OkApiResponse> createVerifiedSession(String email,
                                                                HttpServletRequest request,
                                                                HttpServletResponse response,
                                                                Locale locale) {
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(token);
        SecurityContextHolder.setContext(context);

        request.getSession(true);
        securityContextRepository.saveContext(context, request, response);
        localeResolver.setLocale(request, response, locale);

        return ResponseEntity.ok(new OkApiResponse());
    }

    private void applyRequestLocale(String language, HttpServletRequest request, HttpServletResponse response) {
        if (language == null || language.isBlank()) {
            return;
        }
        localeResolver.setLocale(request, response, Locale.forLanguageTag(language));
    }
}
