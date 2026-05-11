package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.dtos.wordset.WordSetTranslateResponse;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.service.WordSetTranslationService;
import com.betgroup.backend.service.WordSetTranslationValidator;
import com.betgroup.backend.service.YandexApiService;
import com.betgroup.backend.service.YandexSpellerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link WordSetTranslationService}.
 * Проверяют делегирование валидации, вызов Yandex Translate с speller=true,
 * последующую проверку через Yandex Speller и упаковку обоих результатов в DTO,
 * включая graceful degradation Speller'а.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("WordSetTranslationService: юнит-тесты")
class WordSetTranslationServiceTest {

    @Mock
    private YandexApiService yandexApiService;

    @Mock
    private YandexSpellerService yandexSpellerService;

    @Mock
    private WordSetTranslationValidator validator;

    @InjectMocks
    private WordSetTranslationService wordSetTranslationService;

    @Nested
    @DisplayName("translate")
    class Translate {

        /**
         * Чистый ввод: Speller не нашёл коррекций — {@code correctedSource} в ответе остаётся null.
         */
        @Test
        @DisplayName("Чистый исходный текст — correctedSource в ответе null")
        void translatesWithoutCorrectionWhenSpellerEmpty() {
            when(yandexApiService.translate("fire", "en", "ru", true)).thenReturn("огонь");
            when(yandexSpellerService.getCorrectedText("fire", "en")).thenReturn(Optional.empty());

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("fire");
            request.setSourceLanguageCode("en");
            request.setTargetLanguageCode("ru");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("огонь");
            assertThat(response.getCorrectedSource()).isNull();
            verify(validator).validate(request);
            verify(yandexApiService).translate("fire", "en", "ru", true);
            verify(yandexSpellerService).getCorrectedText("fire", "en");
        }

        /**
         * Опечатка в EN-источнике: Translate с speller=true внутри лечит опечатку,
         * Speller возвращает исправленный текст — оба попадают в ответ.
         */
        @Test
        @DisplayName("Опечатка в en-источнике — correctedSource заполняется")
        void returnsCorrectedSourceWhenSpellerFoundTypo() {
            when(yandexApiService.translate("recieve", "en", "ru", true)).thenReturn("получать");
            when(yandexSpellerService.getCorrectedText("recieve", "en"))
                    .thenReturn(Optional.of("receive"));

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("recieve");
            request.setSourceLanguageCode("en");
            request.setTargetLanguageCode("ru");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("получать");
            assertThat(response.getCorrectedSource()).isEqualTo("receive");
        }

        /**
         * Опечатка в RU-источнике: симметричный кейс. Speller поддерживает ru,
         * исправленный текст возвращается.
         */
        @Test
        @DisplayName("Опечатка в ru-источнике — correctedSource заполняется")
        void returnsCorrectedSourceForRussianSource() {
            when(yandexApiService.translate("сабака", "ru", "en", true)).thenReturn("dog");
            when(yandexSpellerService.getCorrectedText("сабака", "ru"))
                    .thenReturn(Optional.of("собака"));

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("сабака");
            request.setSourceLanguageCode("ru");
            request.setTargetLanguageCode("en");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("dog");
            assertThat(response.getCorrectedSource()).isEqualTo("собака");
        }

        /**
         * Источник на неподдерживаемом Speller'ом языке (de/es/fr/it):
         * Speller возвращает empty без сетевого вызова, перевод остаётся.
         */
        @Test
        @DisplayName("Неподдерживаемый Speller'ом язык источника — correctedSource null, перевод есть")
        void leavesCorrectedSourceNullForUnsupportedLanguage() {
            when(yandexApiService.translate("hause", "de", "ru", true)).thenReturn("дом");
            when(yandexSpellerService.getCorrectedText("hause", "de")).thenReturn(Optional.empty());

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("hause");
            request.setSourceLanguageCode("de");
            request.setTargetLanguageCode("ru");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("дом");
            assertThat(response.getCorrectedSource()).isNull();
        }

        /**
         * Speller бросил runtime-ошибку — перевод не должен страдать,
         * {@code correctedSource} тихо null'ится.
         */
        @Test
        @DisplayName("Speller бросил RuntimeException — перевод возвращается, correctedSource null")
        void swallowsSpellerRuntimeFailure() {
            when(yandexApiService.translate("fire", "en", "ru", true)).thenReturn("огонь");
            when(yandexSpellerService.getCorrectedText("fire", "en"))
                    .thenThrow(new RuntimeException("upstream timeout"));

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("fire");
            request.setSourceLanguageCode("en");
            request.setTargetLanguageCode("ru");

            WordSetTranslateResponse response = wordSetTranslationService.translate(request);

            assertThat(response.getTranslatedText()).isEqualTo("огонь");
            assertThat(response.getCorrectedSource()).isNull();
        }

        /**
         * Speller всегда зовётся с {@code sourceLanguageCode} запроса
         * — мы проверяем то, что админ ввёл, а не то, во что переводим.
         */
        @Test
        @DisplayName("Speller получает sourceLanguageCode из запроса")
        void passesSourceLanguageCodeToSpeller() {
            when(yandexApiService.translate("огонь", "ru", "en", true)).thenReturn("fire");
            when(yandexSpellerService.getCorrectedText("огонь", "ru")).thenReturn(Optional.empty());

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("огонь");
            request.setSourceLanguageCode("ru");
            request.setTargetLanguageCode("en");

            wordSetTranslationService.translate(request);

            verify(yandexSpellerService).getCorrectedText("огонь", "ru");
        }

        /**
         * Validator выбросил исключение — ни Yandex Translate, ни Speller не дёргаются.
         */
        @Test
        @DisplayName("Validator выбросил исключение — ни Translate, ни Speller не вызваны")
        void doesNotCallYandexWhenValidationFails() {
            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("hello");
            request.setSourceLanguageCode("zz");
            request.setTargetLanguageCode("ru");

            doThrow(new UnsupportedLanguageException("test reason"))
                    .when(validator).validate(request);
            // lenient — мок Speller'а может не быть вызван, не считаем это ошибкой
            lenient().when(yandexSpellerService.getCorrectedText(anyString(), anyString()))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> wordSetTranslationService.translate(request))
                    .isInstanceOf(UnsupportedLanguageException.class)
                    .hasMessage("test reason");

            verify(yandexApiService, never()).translate(anyString(), anyString(), anyString(), anyBoolean());
            verify(yandexSpellerService, never()).getCorrectedText(anyString(), anyString());
        }

        /**
         * Translate упал — исключение проброшено наверх, Speller всё равно вызывается
         * не должен (порядок: сначала translate, потом speller).
         */
        @Test
        @DisplayName("Translate упал — исключение проброшено, Speller не вызывается")
        void propagatesTranslateFailureWithoutCallingSpeller() {
            when(yandexApiService.translate(eq("fire"), eq("en"), eq("ru"), eq(true)))
                    .thenThrow(new RuntimeException("translate down"));
            lenient().when(yandexSpellerService.getCorrectedText(any(), any()))
                    .thenReturn(Optional.empty());

            WordSetTranslateRequest request = new WordSetTranslateRequest();
            request.setText("fire");
            request.setSourceLanguageCode("en");
            request.setTargetLanguageCode("ru");

            assertThatThrownBy(() -> wordSetTranslationService.translate(request))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessage("translate down");

            verify(yandexSpellerService, never()).getCorrectedText(anyString(), anyString());
        }
    }
}
