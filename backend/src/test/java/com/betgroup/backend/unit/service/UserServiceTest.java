package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.AuthRequest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.repository.UserRepository;
import com.betgroup.backend.service.AuthValidationService;
import com.betgroup.backend.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link UserService}.
 * Проверяют создание пользователя и авто-выбор изучаемого языка по нативному.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService: юнит-тесты")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MessageSource messageSource;

    @Mock
    private AuthValidationService authValidationService;

    @InjectMocks
    private UserService userService;

    @Nested
    @DisplayName("createNewUser")
    class CreateNewUser {

        /**
         * Проверяет, что для пользователя с native=ru изучаемым языком автоматически становится en.
         */
        @Test
        @DisplayName("native=ru — study устанавливается в en")
        void createNewUserWithRussianNativeAssignsEnglishStudy() {
            AuthRequest req = buildRequest("ru");
            when(passwordEncoder.encode("Pass1!")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            User saved = userService.createNewUser(req);

            assertThat(saved.getNativeLanguage()).isEqualTo("ru");
            assertThat(saved.getStudyLanguage()).isEqualTo("en");
        }

        /**
         * Проверяет, что для пользователя с native=en изучаемым языком автоматически становится ru.
         */
        @Test
        @DisplayName("native=en — study устанавливается в ru")
        void createNewUserWithEnglishNativeAssignsRussianStudy() {
            AuthRequest req = buildRequest("en");
            when(passwordEncoder.encode("Pass1!")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            User saved = userService.createNewUser(req);

            assertThat(saved.getNativeLanguage()).isEqualTo("en");
            assertThat(saved.getStudyLanguage()).isEqualTo("ru");
        }

        /**
         * Проверяет, что после set'ов вызывается fail-fast валидация языковой пары.
         */
        @Test
        @DisplayName("после set'ов — validateLanguagePair вызывается с native и study")
        void createNewUserCallsValidateLanguagePair() {
            AuthRequest req = buildRequest("ru");
            when(passwordEncoder.encode("Pass1!")).thenReturn("encoded");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            userService.createNewUser(req);

            verify(authValidationService).validateLanguagePair("ru", "en");
        }

        private AuthRequest buildRequest(String language) {
            AuthRequest req = new AuthRequest();
            req.setLogin("login");
            req.setEmail("user@mail.com");
            req.setPassword("Pass1!");
            req.setLanguage(language);
            return req;
        }
    }
}
