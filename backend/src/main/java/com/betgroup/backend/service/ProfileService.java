package com.betgroup.backend.service;

import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.UpdateProfileRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.security.CustomUserDetails;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.security.Principal;
import java.util.*;

/**
 * Сервис управления профилем пользователя.
 * Обеспечивает просмотр, обновление, удаление профиля и загрузку аватара.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService {
    private final UserService userService;
    private final AvatarStorageService avatarStorageService;
    private final LocaleService localeService;
    private final MessageSource messageSource;
    private final PasswordEncoder passwordEncoder;
    private final AuthValidationService authValidationService;
    private final WordsService wordsService;
    private final StudySessionService studySessionService;
    private final MeterRegistry meterRegistry;

    /**
     * Возвращает профиль текущего аутентифицированного пользователя.
     *
     * @param authentication объект аутентификации
     * @return профиль пользователя
     */
    public ResponseEntity<Profile> getProfile(Authentication authentication) {
        String userEmail = authentication.getName();
        User user = userService.findUserOptionalByEmail(userEmail).orElseThrow(
                () -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        log.info("Запрос профиля пользователя id: {}", user.getId());

        Map<String, String> studyLanguages = new java.util.LinkedHashMap<>(localeService.getStudyLanguages());
        studyLanguages.remove(user.getNativeLanguage());

        Profile profile = new Profile(
                user.getNativeLanguage(),
                user.getStudyLanguage(),
                localeService.getNativeLanguages(),
                studyLanguages,
                user.getLogin(),
                user.getEmail(),
                String.valueOf(user.getId()),
                user.getAvatarUrl(),
                user.getLastDateTraining(),
                user.getRole()
        );

        return ResponseEntity.ok(profile);
    }

    /**
     * Обновляет данные профиля пользователя. При смене email или пароля инвалидирует сессию.
     *
     * @param profileRequest данные для обновления
     * @param request        HTTP-запрос
     * @param principal      текущий пользователь
     * @param locale         локаль запроса
     * @return ответ с результатом обновления
     */
    public ResponseEntity<OkApiResponse> updateProfile(UpdateProfileRequest profileRequest, HttpServletRequest request, Principal principal, Locale locale) {
        String userEmail = principal.getName();
        User user = userService.findUserOptionalByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, locale)
                ));

        boolean sessionInvalidated = false;

        updateNameIfPresent(profileRequest, user);
        sessionInvalidated |= updateEmailIfPresent(profileRequest, user);
        sessionInvalidated |= updatePasswordIfPresent(profileRequest, user);

        userService.save(user);
        log.info("Профиль пользователя id: {} обновлён", user.getId());

        if (sessionInvalidated) {
            request.getSession().invalidate();
            SecurityContextHolder.clearContext();
            log.info("Сессия инвалидирована для пользователя id: {} после смены email/пароля", user.getId());
        }

        return ResponseEntity.ok(new OkApiResponse());
    }

    private void updateNameIfPresent(UpdateProfileRequest request, User user) {
        if (isNotBlank(request.getName())) {
            user.setLogin(request.getName());
        }
    }

    private boolean updateEmailIfPresent(UpdateProfileRequest request, User user) {
        String newEmail = request.getEmail();
        if (isNotBlank(newEmail) && !newEmail.equals(user.getEmail())) {
            authValidationService.validateEmail(newEmail);
            user.setEmail(newEmail);
            return true;
        }
        return false;
    }

    private boolean updatePasswordIfPresent(UpdateProfileRequest request, User user) {
        String newPassword = request.getPassword();
        if (isNotBlank(newPassword)) {
            authValidationService.validatePassword(newPassword);
            user.setPassword(passwordEncoder.encode(newPassword));
            return true;
        }
        return false;
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Загружает аватар пользователя.
     *
     * @param file      файл изображения
     * @param principal текущий пользователь
     * @return ответ с URL нового аватара
     */
    public ResponseEntity<?> uploadAvatar(MultipartFile file, Principal principal){
        String userEmail = principal.getName();
        User user = userService.findUserOptionalByEmail(userEmail)
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        String avatarUrl = avatarStorageService.storeAvatar(file, user.getAvatarUrl());
        user.setAvatarUrl(avatarUrl);
        userService.save(user);

        log.info("Аватар обновлён для пользователя id: {}", user.getId());
        return ResponseEntity.ok(Map.of("avatarUrl", avatarUrl));
    }

    /**
     * Удаляет учётную запись пользователя и все связанные данные.
     *
     * @param principal текущий пользователь
     * @param request   HTTP-запрос
     * @return ответ с результатом удаления
     */
    public ResponseEntity<OkApiResponse> deleteCurrentUser(Principal principal, HttpServletRequest request) {
        User user = userService.findUserOptionalByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        avatarStorageService.deleteAvatar(user.getAvatarUrl());
        userService.deleteUser(user);
        wordsService.deleteAll(user.getId());

        request.getSession().invalidate();
        SecurityContextHolder.clearContext();

        log.info("Пользователь id: {} удалён", user.getId());
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Меняет нативный язык пользователя. При коллизии нового нативного языка с
     * текущим изучаемым свапает изучаемый на противоположный из пары ru/en.
     * Обновляет {@link CustomUserDetails} в текущем SecurityContext, чтобы
     * последующие запросы видели новые языки без релогина, и сбрасывает
     * активную учебную сессию.
     *
     * Если новый нативный совпадает с текущим — метод идемпотентный no-op:
     * не сохраняет пользователя, не трогает SecurityContext и не сносит сессию.
     * Это сознательное отступление от поведения {@link #changeStudyLanguage},
     * чтобы повторный PUT с тем же языком не убивал активную сессию пользователя.
     *
     * @param nativeLanguage код нового нативного языка
     * @param principal      текущий пользователь
     * @return ответ с результатом операции
     */
    @Transactional
    public ResponseEntity<OkApiResponse> changeNativeLanguage(String nativeLanguage, Principal principal) {
        User user = userService.findUserOptionalByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        authValidationService.validateNativeLanguage(nativeLanguage);

        if (nativeLanguage.equals(user.getNativeLanguage())) {
            log.info("Нативный язык пользователя id: {} не изменился (no-op): '{}'", user.getId(), nativeLanguage);
            meterRegistry.counter("widevocab.profile.native_language_changed", "swapped", "noop").increment();
            return ResponseEntity.ok(new OkApiResponse());
        }

        boolean studySwapped = nativeLanguage.equals(user.getStudyLanguage());
        String swappedStudy = studySwapped ? ("ru".equals(nativeLanguage) ? "en" : "ru") : null;
        if (studySwapped) {
            user.setStudyLanguage(swappedStudy);
        }
        user.setNativeLanguage(nativeLanguage);
        userService.save(user);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails details) {
            details.setNativeLanguage(nativeLanguage);
            if (studySwapped) {
                details.setStudyLanguage(swappedStudy);
            }
        }

        studySessionService.getStudySessionByUserId(user.getId())
                .ifPresent(session -> studySessionService.remove(user.getId()));

        meterRegistry.counter("widevocab.profile.native_language_changed",
                "swapped", String.valueOf(studySwapped)).increment();
        log.info("Нативный язык пользователя id: {} изменён на '{}', study свапнут: {}",
                user.getId(), nativeLanguage, studySwapped);
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Меняет изучаемый язык пользователя. Сбрасывает текущую учебную сессию.
     *
     * @param studyLanguage код нового изучаемого языка
     * @param principal     текущий пользователь
     * @return ответ с результатом операции
     */
    public ResponseEntity<OkApiResponse> changeStudyLanguage(String studyLanguage, Principal principal) {
        User user = userService.findUserOptionalByEmail(principal.getName())
                .orElseThrow(() -> new UsernameNotFoundException(
                        messageSource.getMessage("error.auth.failed", null, LocaleContextHolder.getLocale())
                ));

        authValidationService.validateStudyLanguage(studyLanguage);
        authValidationService.validateLanguagePair(user.getNativeLanguage(), studyLanguage);

        user.setStudyLanguage(studyLanguage);
        userService.save(user);

        // Обновляем studyLanguage в Security-сессии, чтобы последующие запросы
        // через CustomUserDetails видели новый язык без перелогина
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails details) {
            details.setStudyLanguage(studyLanguage);
        }

        studySessionService.getStudySessionByUserId(user.getId())
                .ifPresent(session -> studySessionService.remove(user.getId()));

        log.info("Изучаемый язык пользователя id: {} изменён на '{}'", user.getId(), studyLanguage);
        return ResponseEntity.ok(new OkApiResponse());
    }

    /**
     * Выполняет выход пользователя из системы, очищая сессию и cookies.
     *
     * @param request  HTTP-запрос
     * @param response HTTP-ответ
     * @return ответ с результатом выхода
     */
    public ResponseEntity<OkApiResponse> exit(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();

        Cookie cookie = new Cookie("JSESSIONID", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        log.info("Пользователь вышел из системы");
        return ResponseEntity.ok(new OkApiResponse());

    }
}
