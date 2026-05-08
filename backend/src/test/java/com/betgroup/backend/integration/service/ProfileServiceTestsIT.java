package com.betgroup.backend.integration.service;

import com.betgroup.backend.config.BaseIntegrationTest;
import com.betgroup.backend.service.*;
import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.Profile;
import com.betgroup.backend.dtos.UpdateProfileRequest;
import com.betgroup.backend.entities.Role;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.repository.UserRepository;
import com.betgroup.backend.repository.WordRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.Locale;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Интеграционные тесты для {@link ProfileService}.
 * Проверяют сквозные сценарии работы с профилем пользователя с реальной БД (Testcontainers).
 * AvatarStorageService и YandexApiService мокируются.
 */
@DisplayName("ProfileService: интеграционные тесты")
class ProfileServiceTestsIT extends BaseIntegrationTest {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StudySessionService studySessionService;

    @Autowired
    private StudySessionService studySessionService;

    @MockitoBean
    private AvatarStorageService avatarStorageService;

    @MockitoBean
    private YandexApiService yandexApiService;

    private User testUser;

    @BeforeEach
    void setUp() {
        wordRepository.deleteAll();

        testUser = createAndSaveUser();
    }

    @Nested
    @DisplayName("getProfile")
    class GetProfile {

        /**
         * Проверяет получение профиля из реальной БД.
         */
        @Test
        @DisplayName("пользователь в БД — возвращает корректный профиль")
        @Transactional
        void getProfileReturnsDataFromDb() {
            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn(testUser.getEmail());

            ResponseEntity<Profile> response = profileService.getProfile(auth);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            Profile profile = response.getBody();
            assertThat(profile.getEmail()).isEqualTo(testUser.getEmail());
            assertThat(profile.getName()).isEqualTo("testuser");
            assertThat(profile.getNativeLanguage()).isEqualTo("ru");
            assertThat(profile.getUserId()).isEqualTo(String.valueOf(testUser.getId()));
            assertThat(profile.getNativeLanguages()).isNotEmpty();
            assertThat(profile.getRole()).isEqualTo(Role.USER);
        }

        /**
         * Проверяет исключение при запросе профиля несуществующего пользователя.
         */
        @Test
        @DisplayName("пользователь не в БД — выбрасывает UsernameNotFoundException")
        @Transactional
        void getProfileNotFoundThrows() {
            Authentication auth = mock(Authentication.class);
            when(auth.getName()).thenReturn("nonexistent@test.com");

            assertThatThrownBy(() -> profileService.getProfile(auth))
                    .isInstanceOf(UsernameNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateProfile")
    class UpdateProfile {

        /**
         * Проверяет обновление имени пользователя в реальной БД.
         */
        @Test
        @DisplayName("обновление имени — сохраняет в БД")
        @Transactional
        void updateProfileNamePersistsInDb() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn(testUser.getEmail());

            HttpServletRequest request = mock(HttpServletRequest.class);

            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setName("NewTestName");

            ResponseEntity<OkApiResponse> response = profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);

            User updated = userRepository.findById(testUser.getId()).orElseThrow();
            assertThat(updated.getLogin()).isEqualTo("NewTestName");
        }

        /**
         * Проверяет обновление пароля — хешируется и сохраняется в БД.
         */
        @Test
        @DisplayName("обновление пароля — хешируется и сохраняется")
        @Transactional
        void updateProfilePasswordHashedInDb() {
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn(testUser.getEmail());

            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession()).thenReturn(session);

            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setPassword("NewPass1!");

            profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            User updated = userRepository.findById(testUser.getId()).orElseThrow();
            assertThat(passwordEncoder.matches("NewPass1!", updated.getPassword())).isTrue();
        }

        /**
         * Проверяет обновление email в реальной БД.
         */
        @Test
        @DisplayName("обновление email — сохраняет новый email")
        @Transactional
        void updateProfileEmailPersistsInDb() {
            String newEmail = "newemail_" + System.nanoTime() + "@test.com";
            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn(testUser.getEmail());

            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession()).thenReturn(session);

            UpdateProfileRequest profileRequest = new UpdateProfileRequest();
            profileRequest.setEmail(newEmail);

            profileService.updateProfile(profileRequest, request, principal, Locale.forLanguageTag("ru"));

            User updated = userRepository.findById(testUser.getId()).orElseThrow();
            assertThat(updated.getEmail()).isEqualTo(newEmail);
        }
    }

    @Nested
    @DisplayName("deleteCurrentUser")
    class DeleteCurrentUser {

        /**
         * Проверяет полное удаление пользователя из реальной БД.
         */
        @Test
        @DisplayName("удаление пользователя — удаляет из БД")
        @Transactional
        void deleteCurrentUserRemovesFromDb() {
            Long userId = testUser.getId();

            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn(testUser.getEmail());

            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpSession session = mock(HttpSession.class);
            when(request.getSession()).thenReturn(session);

            ResponseEntity<OkApiResponse> response = profileService.deleteCurrentUser(principal, request);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(userRepository.findById(userId)).isEmpty();
        }
    }

    @Nested
    @DisplayName("exit")
    class Exit {

        /**
         * Проверяет корректный выход из системы.
         */
        @Test
        @DisplayName("выход — возвращает OK")
        @Transactional
        void exitReturnsOk() {
            HttpServletRequest request = mock(HttpServletRequest.class);
            HttpServletResponse response = mock(HttpServletResponse.class);
            when(request.getSession(false)).thenReturn(null);

            ResponseEntity<OkApiResponse> result = profileService.exit(request, response);

            assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(result.getBody().isOk()).isTrue();
        }
    }

    @Nested
    @DisplayName("changeNativeLanguage")
    class ChangeNativeLanguage {

        /**
         * Полный сценарий ТЗ: пользователь (native=ru, study=en), активная Redis-сессия.
         * Смена native на en должна свапнуть study на ru, сохранить пару в БД и
         * удалить активную сессию.
         */
        @Test
        @DisplayName("смена native при коллизии — свапает пару в БД и сносит Redis-сессию")
        @Transactional
        void changeNativeLanguageWithCollisionPersistsSwappedPairAndDropsRedisSession() {
            assertThat(testUser.getNativeLanguage()).isEqualTo("ru");
            assertThat(testUser.getStudyLanguage()).isEqualTo("en");

            StudySession session = new StudySession();
            session.setUserId(testUser.getId());
            session.setStudyLanguage("en");
            session.setNativeLanguage("ru");
            session.setCurrentStage(ExerciseStage.ADD_WORD);
            studySessionService.save(session);
            assertThat(studySessionService.getStudySessionByUserId(testUser.getId())).isPresent();

            Principal principal = mock(Principal.class);
            when(principal.getName()).thenReturn(testUser.getEmail());

            OkApiResponse response = profileService.changeNativeLanguage("en", principal);

            assertThat(response.isOk()).isTrue();

            User updated = userRepository.findById(testUser.getId()).orElseThrow();
            assertThat(updated.getNativeLanguage()).isEqualTo("en");
            assertThat(updated.getStudyLanguage()).isEqualTo("ru");

            assertThat(studySessionService.getStudySessionByUserId(testUser.getId())).isEmpty();
        }
    }

    private User createAndSaveUser() {
        AuthRequest authRequest = new AuthRequest();
        authRequest.setLogin("testuser");
        authRequest.setEmail("proftest_" + System.nanoTime() + "@test.com");
        authRequest.setPassword("TestPass1!");
        authRequest.setLanguage("ru");

        return userService.createNewUser(authRequest);
    }
}
