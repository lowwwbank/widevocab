package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.dtos.wordset.WordSetTranslateResponse;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.service.WordSetTranslationService;
import com.betgroup.backend.service.WordSetTranslationValidator;
import com.betgroup.backend.service.YandexApiService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link WordSetTranslationService}.
 * Проверяют делегирование валидации в {@link WordSetTranslationValidator}
 * и вызов Yandex API с включённым флагом speller на корректных входных данных.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordSetTranslationService: юнит-тесты")
class WordSetTranslationServiceTest {

    @Mock
    private YandexApiService yandexApiService;

    @Mock
    private WordSetTranslationValidator validator;

    @InjectMocks
    private WordSetTranslationService wordSetTranslationService;

    @Nested
    @DisplayName("translate")
    class Translate {

        /**
         * Базовый сценарий: validator проходит, Yandex возвращает перевод —
         * сервис делегирует с speller=true и оборачивает результат в DTO.
         */
        @Test
        @DisplayName("Валидация прошла — вызывает Yandex с speller=true и возвращает перевод")
        void translatesWithSpellerEnabledOnValidRequest() {
            when(yandexApiService.translate("fire", "en", "ru", true)).thenReturn("огонь");

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("fire");
            request.setSourceLanguageCode("en");
            request.setTargetLanguageCode("ru");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("огонь");
            verify(validator).validate(request);
            verify(yandexApiService).translate("fire", "en", "ru", true);
        }

        /**
         * Перевод в обратную сторону (native → study) — тоже делегирует Yandex с speller=true.
         */
        @Test
        @DisplayName("Перевод native → study также делегирует Yandex с speller=true")
        void translatesFromNativeToStudy() {
            when(yandexApiService.translate("огонь", "ru", "en", true)).thenReturn("fire");

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("огонь");
            request.setSourceLanguageCode("ru");
            request.setTargetLanguageCode("en");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("fire");
        }

        /**
         * Validator выбросил исключение — Yandex API не вызывается, исключение пробрасывается выше.
         */
        @Test
        @DisplayName("Validator выбросил исключение — Yandex не вызван, исключение проброшено")
        void doesNotCallYandexWhenValidationFails() {
            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("hello");
            request.setSourceLanguageCode("zz");
            request.setTargetLanguageCode("ru");

            doThrow(new UnsupportedLanguageException("test reason"))
                    .when(validator).validate(request);

            assertThatThrownBy(() -> wordSetTranslationService.translate(request))
                    .isInstanceOf(UnsupportedLanguageException.class)
                    .hasMessage("test reason");

            verify(yandexApiService, never()).translate(anyString(), anyString(), anyString(), anyBoolean());
        }
    }
}
