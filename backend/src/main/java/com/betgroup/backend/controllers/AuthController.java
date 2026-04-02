package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.ForgotPasswordRequest;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.ResetPasswordRequest;
import com.betgroup.backend.dtos.VerifyCodeRequest;
import com.betgroup.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер аутентификации и управления учётными записями.
 * Обрабатывает регистрацию, вход, подтверждение кода и сброс пароля.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Аутентификация", description = "Эндпоинты для регистрации, входа, подтверждения кода и сброса пароля")
public class AuthController {
    private final AuthService authService;

    /**
     * Регистрирует нового пользователя.
     *
     * @param req      данные для регистрации (email и пароль)
     * @param request  HTTP-запрос для извлечения метаданных сессии
     * @param response HTTP-ответ для установки cookies
     * @return ответ с результатом регистрации
     */
    @PostMapping("/register")
    @Operation(
            summary = "Регистрация нового пользователя",
            description = "Создаёт учётную запись по email и паролю. При успехе отправляет код подтверждения на указанный email."
    )
    public ResponseEntity<OkApiResponse> register(@RequestBody AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.register(req, request, response);
    }

    /**
     * Выполняет вход пользователя в систему.
     *
     * @param req      данные для входа (email и пароль)
     * @param request  HTTP-запрос для извлечения метаданных сессии
     * @param response HTTP-ответ для установки cookies
     * @return ответ с результатом аутентификации
     */
    @PostMapping("/login")
    @Operation(
            summary = "Вход в систему",
            description = "Аутентифицирует пользователя по email и паролю. Возвращает токен доступа при успешном входе."
    )
    public ResponseEntity<OkApiResponse> login(@RequestBody AuthRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.login(req, request, response);
    }

    /**
     * Подтверждает код верификации, отправленный на email пользователя.
     *
     * @param req      запрос с кодом подтверждения
     * @param request  HTTP-запрос для извлечения метаданных сессии
     * @param response HTTP-ответ для установки cookies
     * @return ответ с результатом верификации
     */
    @PostMapping("/verify-code")
    @Operation(
            summary = "Подтверждение кода верификации",
            description = "Проверяет код, отправленный на email пользователя. При успехе активирует учётную запись."
    )
    public ResponseEntity<OkApiResponse> verifyCode(@RequestBody VerifyCodeRequest req, HttpServletRequest request, HttpServletResponse response) {
        return authService.verifyCode(req, request, response);
    }

    /**
     * Повторно отправляет код подтверждения на email пользователя.
     *
     * @param req запрос с данными для повторной отправки кода
     * @return ответ с результатом повторной отправки
     */
    @PostMapping("/resend-code")
    @Operation(
            summary = "Повторная отправка кода подтверждения",
            description = "Генерирует и отправляет новый код верификации на email пользователя. Предыдущий код становится недействительным."
    )
    public ResponseEntity<OkApiResponse> resendCode(@RequestBody VerifyCodeRequest req) {
        return authService.resendCode(req);
    }

    /**
     * Инициирует процедуру восстановления пароля.
     *
     * @param req запрос с email пользователя
     * @return ответ с результатом отправки инструкций по сбросу пароля
     */
    @PostMapping("/forgot-password")
    @Operation(
            summary = "Запрос на восстановление пароля",
            description = "Отправляет на указанный email инструкции для сброса пароля. Если email не найден, возвращает ошибку."
    )
    public ResponseEntity<OkApiResponse> forgotPassword(@RequestBody ForgotPasswordRequest req) {
        return authService.forgotPassword(req);
    }

    /**
     * Сбрасывает пароль пользователя на новый.
     *
     * @param req запрос с токеном сброса и новым паролем
     * @return ответ с результатом смены пароля
     */
    @PostMapping("/reset-password")
    @Operation(
            summary = "Сброс пароля",
            description = "Устанавливает новый пароль по токену сброса. Токен должен быть действительным и не просроченным."
    )
    public ResponseEntity<OkApiResponse> resetPassword(@RequestBody ResetPasswordRequest req) {
        return authService.resetPassword(req);
    }
}
