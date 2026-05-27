package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.service.LocaleService;
import com.betgroup.backend.service.WordSetTranslationValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link WordSetTranslationValidator}.
 * Проверяют правила валидации языковой пары и содержание сообщений об ошибках,
 * которые попадают в логи через {@code GlobalExceptionHandler}.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordSetTranslationValidator: юнит-тесты")
class WordSetTranslationValidatorTest {

    @Mock
    private LocaleService localeService;

    @InjectMocks
    private WordSetTranslationValidator validator;

    private WordSetTranslateRequest request(String source, String target) {
        WordSetTranslateRequest req = new WordSetTranslateRequest();
        req.setText("text");
        req.setSourceLanguageCode(source);
        req.setTargetLanguageCode(target);
        return req;
    }

    @Nested
    @DisplayName("validate")
    class Validate {

        /**
         * Оба языка поддерживаются и различаются — исключение не выбрасывается.
         */
        @Test
        @DisplayName("Оба языка валидны и различаются — не падает")
        void passesOnValidPair() {
            when(localeService.isStudyLanguageSupported("en")).thenReturn(true);
            when(localeService.isStudyLanguageSupported("ru")).thenReturn(true);

            assertThatCode(() -> validator.validate(request("en", "ru")))
                    .doesNotThrowAnyException();
        }

        /**
         * Source-язык не поддерживается — UnsupportedLanguageException с указанием кода в сообщении.
         */
        @Test
        @DisplayName("Source-язык не поддерживается — исключение с указанием кода в сообщении")
        void rejectsUnsupportedSourceLanguageWithMessage() {
            when(localeService.isStudyLanguageSupported("zz")).thenReturn(false);

            assertThatThrownBy(() -> validator.validate(request("zz", "ru")))
                    .isInstanceOf(UnsupportedLanguageException.class)
                    .hasMessageContaining("zz");
        }

        /**
         * Target-язык не поддерживается — UnsupportedLanguageException с указанием кода в сообщении.
         */
        @Test
        @DisplayName("Target-язык не поддерживается — исключение с указанием кода в сообщении")
        void rejectsUnsupportedTargetLanguageWithMessage() {
            when(localeService.isStudyLanguageSupported("en")).thenReturn(true);
            when(localeService.isStudyLanguageSupported("zz")).thenReturn(false);

            assertThatThrownBy(() -> validator.validate(request("en", "zz")))
                    .isInstanceOf(UnsupportedLanguageException.class)
                    .hasMessageContaining("zz");
        }

        /**
         * Source совпадает с target — UnsupportedLanguageException с указанием кода в сообщении.
         */
        @Test
        @DisplayName("Source совпадает с target — исключение с указанием кода в сообщении")
        void rejectsSameSourceAndTargetWithMessage() {
            when(localeService.isStudyLanguageSupported("en")).thenReturn(true);

            assertThatThrownBy(() -> validator.validate(request("en", "en")))
                    .isInstanceOf(UnsupportedLanguageException.class)
                    .hasMessageContaining("en");
        }
    }
}
