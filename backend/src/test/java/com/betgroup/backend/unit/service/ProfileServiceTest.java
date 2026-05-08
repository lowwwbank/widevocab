package com.betgroup.backend.unit.service;

import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.dtos.UpdateProfileRequest;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.security.CustomUserDetails;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Юнит-тесты для {@link ProfileService}.
 * Проверяют получение профиля, обновление данных, загрузку аватара,
 * удаление пользователя и выход из системы.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProfileService: юнит-тесты")
class ProfileServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private AvatarStorageService avatarStorageService;

    @Mock
    private LocaleService localeService;

    @Mock
    private MessageSource messageSource;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthValidationService authValidationService;

    @Mock
    private WordsService wordsService;

    @Mock
    private StudySessionService studySessionService;

    @InjectMocks
    private ProfileService profileService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@mail.com");
        testUser.setLogin("TestUser");
        testUser.setPassword("encoded");
        testUser.setNativeLanguage("ru");
        testUser.setStudyLanguage("en");
        testUser.setAvatarUrl("/uploads/avatars/test.jpg");
        testUser.setLastDateTraining(LocalDate.of(2026, 4, 1));
    }

    @Nested
    @DisplayName("getProfile")
    class GetProfile {

        /**
         * Проверяет успешное получение профиля пользователя.
         */
        @Test
        @DisplayName("пользователь найден — возвращает профиль со всеми полями")
        void getProfileSuccess() {
            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));
            when(localeService.getNativeLanguages()).thenReturn(Map.of("ru", "Русский", "en", "English"));
            when(localeService.getStudyLanguages()).thenReturn(Map.of("en", "English", "es", "Español"));

            ResponseEntity<Profile> response = profileService.getProfile(auth);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            Profile profile = response.getBody();
            assertThat(profile.getNativeLanguage()).isEqualTo("ru");
            assertThat(profile.getStudyLanguage()).isEqualTo("en");
            assertThat(profile.getName()).isEqualTo("TestUser");
            assertThat(profile.getEmail()).isEqualTo("test@mail.com");
            assertThat(profile.getUserId()).isEqualTo("1");
            assertThat(profile.getAvatarUrl()).isEqualTo("/uploads/avatars/test.jpg");
            assertThat(profile.getLastDateTraining()).isEqualTo(LocalDate.of(2026, 4, 1));
            assertThat(profile.getNativeLanguages()).containsEntry("ru", "Русский");
            assertThat(profile.getRole()).isEqualTo(Role.USER);
        }

        /**
         * Проверяет, что для пользователя с ролью ADMIN в ответе возвращается {@code Role.ADMIN}.
         */
        @Test
        @DisplayName("пользователь-админ — profile.role = ADMIN")
        void getProfileAdminReturnsAdminRole() {
            testUser.setRole(Role.ADMIN);
            Authentication authentication = mock(Authentication.class);
            when(authentication.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));
            when(localeService.getNativeLanguages()).thenReturn(Map.of("ru", "Русский"));
            when(localeService.getStudyLanguages()).thenReturn(Map.of("en", "English"));

            ResponseEntity<Profile> response = profileService.getProfile(authentication);

            assertThat(response.getBody().getRole()).isEqualTo(Role.ADMIN);
        }

        /**
         * Проверяет, что при отсутствии пользователя выбрасывается UsernameNotFoundException.
         */
        @Test
        @DisplayName("пользователь не найден — выбрасывает UsernameNotFoundException")
        void getProfileUserNotFound() {
            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn("unknown@mail.com");
            when(userService.findUserOptionalByEmail("unknown@mail.com")).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("error.auth.failed"), isNull(), any(Locale.class))).thenReturn("Auth failed");

            assertThatThrownBy(() -> profileService.getProfile(auth))
                    .isInstanceOf(UsernameNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateProfile")
    class UpdateProfile {

        /**
         * Проверяет обновление только имени — сессия не инвалидируется.
         */
        @Test
        @DisplayName("обновление имени — сохраняет, сессия не инвалидируется")
        void updateProfileNameOnly() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            HttpServletRequest request = mock(HttpServletRequest.class);
            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setName("NewName");

            ResponseEntity<OkApiResponse> response = profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(testUser.getLogin()).isEqualTo("NewName");
            verify(userService).save(testUser);
            verify(request, never()).getSession();
        }

        /**
         * Проверяет обновление email — сессия инвалидируется.
         */
        @Test
        @DisplayName("обновление email — инвалидирует сессию")
        void updateProfileEmailInvalidatesSession() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession()).thenReturn(session);

            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setEmail("new@mail.com");

            profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            assertThat(testUser.getEmail()).isEqualTo("new@mail.com");
            verify(authValidationService).validateEmail("new@mail.com");
            verify(session).invalidate();
        }

        /**
         * Проверяет обновление пароля — пароль кодируется, сессия инвалидируется.
         */
        @Test
        @DisplayName("обновление пароля — кодирует пароль и инвалидирует сессию")
        void updateProfilePasswordInvalidatesSession() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.encode("NewPass1!")).thenReturn("encodedNewPass");

            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession()).thenReturn(session);

            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setPassword("NewPass1!");

            profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            assertThat(testUser.getPassword()).isEqualTo("encodedNewPass");
            verify(authValidationService).validatePassword("NewPass1!");
            verify(session).invalidate();
        }

        /**
         * Проверяет, что одинаковый email не вызывает инвалидацию сессии.
         */
        @Test
        @DisplayName("тот же email — сессия не инвалидируется")
        void updateProfileSameEmailNoSessionInvalidation() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            HttpServletRequest request = mock(HttpServletRequest.class);
            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setEmail("test@mail.com");

            profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            verify(request, never()).getSession();
        }

        /**
         * Проверяет, что пустые/null поля не обновляются.
         */
        @Test
        @DisplayName("все поля пустые — ничего не обновляет")
        void updateProfileEmptyFieldsNoChanges() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            HttpServletRequest request = mock(HttpServletRequest.class);
            UpdateProfileRequest profileRequest = new UpdateProfileRequest();

            profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            assertThat(testUser.getLogin()).isEqualTo("TestUser");
            assertThat(testUser.getEmail()).isEqualTo("test@mail.com");
            verify(userService).save(testUser);
        }

        /**
         * Проверяет, что при отсутствии пользователя выбрасывается исключение.
         */
        @Test
        @DisplayName("пользователь не найден — выбрасывает UsernameNotFoundException")
        void updateProfileUserNotFound() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("unknown@mail.com");
            when(userService.findUserOptionalByEmail("unknown@mail.com")).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("error.auth.failed"), isNull(), any(Locale.class))).thenReturn("Failed");

            HttpServletRequest request = mock(HttpServletRequest.class);
            UpdateProfileRequest profileRequest = new UpdateProfileRequest();

            assertThatThrownBy(() -> profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru")))
                    .isInstanceOf(UsernameNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("uploadAvatar")
    class UploadAvatar {

        /**
         * Проверяет успешную загрузку аватара.
         */
        @Test
        @DisplayName("валидный файл — сохраняет URL и возвращает его")
        void uploadAvatarSuccess() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            MultipartFile file = mock(MultipartFile.class);
            when(avatarStorageService.storeAvatar(file, "/uploads/avatars/test.jpg")).thenReturn("/uploads/avatars/new.jpg");

            ResponseEntity<?> response = profileService.uploadAvatar(file, principal);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(testUser.getAvatarUrl()).isEqualTo("/uploads/avatars/new.jpg");
            verify(userService).save(testUser);

            @SuppressWarnings("unchecked")
            Map<String, String> body = (Map<String, String>) response.getBody();
            assertThat(body).containsEntry("avatarUrl", "/uploads/avatars/new.jpg");
        }

        /**
         * Проверяет, что при отсутствии пользователя выбрасывается исключение.
         */
        @Test
        @DisplayName("пользователь не найден — выбрасывает UsernameNotFoundException")
        void uploadAvatarUserNotFound() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("unknown@mail.com");
            when(userService.findUserOptionalByEmail("unknown@mail.com")).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("error.auth.failed"), isNull(), any(Locale.class))).thenReturn("Failed");

            MultipartFile file = mock(MultipartFile.class);

            assertThatThrownBy(() -> profileService.uploadAvatar(file, principal))
                    .isInstanceOf(UsernameNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deleteCurrentUser")
    class DeleteCurrentUser {

        /**
         * Проверяет полное удаление пользователя: аватар, данные, слова, сессия.
         */
        @Test
        @DisplayName("пользователь найден — удаляет аватар, пользователя, слова и сессию")
        void deleteCurrentUserSuccess() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession()).thenReturn(session);

            ResponseEntity<OkApiResponse> response = profileService.deleteCurrentUser(principal, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            verify(avatarStorageService).deleteAvatar("/uploads/avatars/test.jpg");
            verify(userService).deleteUser(testUser);
            verify(wordsService).deleteAll(1L);
            verify(session).invalidate();
        }

        /**
         * Проверяет, что при отсутствии пользователя выбрасывается исключение.
         */
        @Test
        @DisplayName("пользователь не найден — выбрасывает UsernameNotFoundException")
        void deleteCurrentUserNotFound() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("unknown@mail.com");
            when(userService.findUserOptionalByEmail("unknown@mail.com")).thenReturn(Optional.empty());
            when(messageSource.getMessage(eq("error.auth.failed"), isNull(), any(Locale.class))).thenReturn("Failed");

            HttpServletRequest request = mock(HttpServletRequest.class);

            assertThatThrownBy(() -> profileService.deleteCurrentUser(principal, request))
                    .isInstanceOf(UsernameNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("changeNativeLanguage")
    class ChangeNativeLanguage {

        @AfterEach
        void clearSecurityContext() {
            SecurityContextHolder.clearContext();
        }

        /**
         * Проверяет, что при коллизии нового нативного со study сервис свапает study
         * на противоположный из ru/en и сохраняет обновлённого пользователя.
         */
        @Test
        @DisplayName("новый native совпадает со study — свапает study на противоположный")
        void changeNativeLanguageWhenNewNativeEqualsStudySwapsStudyToOpposite() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            OkApiResponse response = profileService.changeNativeLanguage("en", principal);

            assertThat(response.isOk()).isTrue();
            assertThat(testUser.getNativeLanguage()).isEqualTo("en");
            assertThat(testUser.getStudyLanguage()).isEqualTo("ru");
            verify(authValidationService).validateNativeLanguage("en");
            verify(userService).save(testUser);
        }

        /**
         * Проверяет, что при отсутствии коллизии новый нативный язык
         * не задевает изучаемый.
         */
        @Test
        @DisplayName("новый native не совпадает со study — study остаётся прежним")
        void changeNativeLanguageWhenNewNativeDiffersFromStudyDoesNotTouchStudy() {
            testUser.setStudyLanguage("es");
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            OkApiResponse response = profileService.changeNativeLanguage("en", principal);

            assertThat(response.isOk()).isTrue();
            assertThat(testUser.getNativeLanguage()).isEqualTo("en");
            assertThat(testUser.getStudyLanguage()).isEqualTo("es");
            verify(userService).save(testUser);
        }

        /**
         * Проверяет, что при коллизии оба поля CustomUserDetails в SecurityContext
         * обновляются — без релогина.
         */
        @Test
        @DisplayName("CustomUserDetails в SecurityContext обновляется обоими полями при свапе")
        void changeNativeLanguageUpdatesCustomUserDetails() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            CustomUserDetails details = new CustomUserDetails(1L, "test@mail.com", "encoded", "ru", "en", Role.USER);
            SecurityContext context = new SecurityContextImpl();
            context.setAuthentication(new UsernamePasswordAuthenticationToken(details, "encoded", details.getAuthorities()));
            SecurityContextHolder.setContext(context);

            profileService.changeNativeLanguage("en", principal);

            assertThat(details.getNativeLanguage()).isEqualTo("en");
            assertThat(details.getStudyLanguage()).isEqualTo("ru");
        }

        /**
         * Проверяет, что активная Redis-сессия удаляется при смене нативного языка.
         */
        @Test
        @DisplayName("активная учебная сессия — удаляется")
        void changeNativeLanguageRemovesActiveStudySession() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));

            StudySession session = new StudySession();
            session.setUserId(1L);
            when(studySessionService.getStudySessionByUserId(1L)).thenReturn(Optional.of(session));

            profileService.changeNativeLanguage("en", principal);

            verify(studySessionService).remove(1L);
        }

        /**
         * Проверяет, что неподдерживаемый код языка приводит к UnsupportedLanguageException
         * (валидация делегируется AuthValidationService).
         */
        @Test
        @DisplayName("неподдерживаемый язык — пробрасывает UnsupportedLanguageException")
        void changeNativeLanguageUnsupportedLanguageThrows() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn("test@mail.com");
            when(userService.findUserOptionalByEmail("test@mail.com")).thenReturn(Optional.of(testUser));
            doThrow(new UnsupportedLanguageException()).when(authValidationService).validateNativeLanguage("xx");

            assertThatThrownBy(() -> profileService.changeNativeLanguage("xx", principal))
                    .isInstanceOf(UnsupportedLanguageException.class);

            verify(userService, never()).save(any());
            verify(studySessionService, never()).remove(any());
        }
    }

    @Nested
    @DisplayName("exit")
    class Exit {

        /**
         * Проверяет корректный выход: инвалидация сессии, очистка контекста, удаление cookie.
         */
        @Test
        @DisplayName("активная сессия — инвалидирует, очищает контекст, удаляет cookie")
        void exitWithActiveSession() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession(false)).thenReturn(session);

            ResponseEntity<OkApiResponse> result = profileService.exit(request, response);

            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            verify(session).invalidate();

            ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
            verify(response).addCookie(cookieCaptor.capture());
            Cookie cookie = cookieCaptor.getValue();
            assertThat(cookie.getName()).isEqualTo("JSESSIONID");
            assertThat(cookie.getMaxAge()).isZero();
        }

        /**
         * Проверяет выход без активной сессии — не выбрасывает исключение.
         */
        @Test
        @DisplayName("нет активной сессии — выполняется без ошибок")
        void exitWithNoSession() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);
            when(request.getSession(false)).thenReturn(null);

            ResponseEntity<OkApiResponse> result = profileService.exit(request, response);

            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
        }
    }
}
