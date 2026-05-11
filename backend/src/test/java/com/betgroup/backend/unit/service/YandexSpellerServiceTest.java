package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.yandex.YandexSpellerCorrection;
import com.betgroup.backend.service.YandexSpellerClient;
import com.betgroup.backend.service.YandexSpellerService;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для {@link YandexSpellerService}.
 * Покрывают коррекцию опечаток, реконструкцию текста с подменой по позициям,
 * фильтр по поддерживаемым языкам и тихий фолбэк на ошибках Feign.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("YandexSpellerService: юнит-тесты")
class YandexSpellerServiceTest {

    @Mock
    private YandexSpellerClient spellerClient;

    private MeterRegistry meterRegistry;
    private YandexSpellerService spellerService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        spellerService = new YandexSpellerService(spellerClient, meterRegistry);
    }

    @Nested
    @DisplayName("getCorrectedText")
    class GetCorrectedText {

        /**
         * Одно слово с опечаткой — Speller возвращает корректировку,
         * сервис собирает исправленный текст подменой s[0] по позиции.
         */
        @Test
        @DisplayName("одно слово с опечаткой — возвращает исправленный текст")
        void returnsCorrectedTextForSingleTypo() {
            when(spellerClient.checkText("recieve", "en")).thenReturn(List.of(
                    correction(0, 7, "recieve", List.of("receive"))
            ));

            Optional<String> result = spellerService.getCorrectedText("recieve", "en");

            assertThat(result).contains("receive");
        }

        /**
         * Фраза из нескольких слов с одной опечаткой — сервис подменяет только
         * ошибочный фрагмент, остальное остаётся без изменений.
         */
        @Test
        @DisplayName("multi-word — подменяется только ошибочный фрагмент по pos/len")
        void replacesOnlyMisspelledFragmentInPhrase() {
            when(spellerClient.checkText("I have a cet", "en")).thenReturn(List.of(
                    correction(9, 3, "cet", List.of("cat", "set"))
            ));

            Optional<String> result = spellerService.getCorrectedText("I have a cet", "en");

            assertThat(result).contains("I have a cat");
        }

        /**
         * Несколько опечаток в одной фразе — все подменяются, итоговый текст корректен.
         */
        @Test
        @DisplayName("несколько опечаток — все подменяются, итоговый текст корректен")
        void replacesMultipleTyposPreservingPositions() {
            when(spellerClient.checkText("recieve teh letter", "en")).thenReturn(List.of(
                    correction(0, 7, "recieve", List.of("receive")),
                    correction(8, 3, "teh", List.of("the"))
            ));

            Optional<String> result = spellerService.getCorrectedText("recieve teh letter", "en");

            assertThat(result).contains("receive the letter");
        }

        /**
         * Speller вернул пустой список — текст корректен, возвращаем empty.
         */
        @Test
        @DisplayName("Speller не нашёл ошибок — Optional.empty")
        void returnsEmptyWhenNoCorrections() {
            when(spellerClient.checkText("receive", "en")).thenReturn(Collections.emptyList());

            Optional<String> result = spellerService.getCorrectedText("receive", "en");

            assertThat(result).isEmpty();
        }

        /**
         * Speller вернул null (теоретически) — пустой результат без NPE.
         */
        @Test
        @DisplayName("Speller вернул null — Optional.empty, без NPE")
        void returnsEmptyWhenResponseNull() {
            when(spellerClient.checkText(anyString(), anyString())).thenReturn(null);

            Optional<String> result = spellerService.getCorrectedText("receive", "en");

            assertThat(result).isEmpty();
        }

        /**
         * Язык не поддерживается Speller (не ru/en) — клиент не вызывается, возвращаем empty.
         */
        @Test
        @DisplayName("язык не ru/en — клиент не вызывается, Optional.empty")
        void skipsClientForUnsupportedLanguage() {
            Optional<String> result = spellerService.getCorrectedText("casa", "es");

            assertThat(result).isEmpty();
            verify(spellerClient, never()).checkText(anyString(), anyString());
        }

        /**
         * Поддерживаемый язык ru — клиент вызывается.
         */
        @Test
        @DisplayName("язык ru — Speller вызывается, корректировка возвращается")
        void worksForRussianLanguage() {
            when(spellerClient.checkText("сабака", "ru")).thenReturn(List.of(
                    correction(0, 6, "сабака", List.of("собака"))
            ));

            Optional<String> result = spellerService.getCorrectedText("сабака", "ru");

            assertThat(result).contains("собака");
        }

        /**
         * Коррекция с пустым массивом s — пропускается. Если все коррекции пустые,
         * текст не меняется и возвращаем empty.
         */
        @Test
        @DisplayName("коррекция с пустым списком s — пропускается")
        void skipsCorrectionWithEmptySuggestions() {
            when(spellerClient.checkText("xyz", "en")).thenReturn(List.of(
                    correction(0, 3, "xyz", Collections.emptyList())
            ));

            Optional<String> result = spellerService.getCorrectedText("xyz", "en");

            assertThat(result).isEmpty();
        }

        /**
         * FeignException — глотаем, возвращаем empty, исключение наружу не пробрасываем.
         */
        @Test
        @DisplayName("FeignException — Optional.empty, исключение не пробрасывается")
        void swallowsFeignExceptionReturningEmpty() {
            when(spellerClient.checkText(anyString(), anyString())).thenThrow(serverError());

            Optional<String> result = spellerService.getCorrectedText("recieve", "en");

            assertThat(result).isEmpty();
        }

        /**
         * На успехе пишется метрика widevocab.yandex.calls с op=speller, status=ok.
         */
        @Test
        @DisplayName("успех — метрика op=speller, status=ok")
        void recordsOkMetricOnSuccess() {
            when(spellerClient.checkText(any(), any())).thenReturn(Collections.emptyList());

            spellerService.getCorrectedText("receive", "en");

            double calls = meterRegistry.counter(
                    "widevocab.yandex.calls", "op", "speller", "status", "ok").count();
            assertThat(calls).isEqualTo(1.0);
        }

        /**
         * На FeignException пишется метрика op=speller, status=error.
         */
        @Test
        @DisplayName("FeignException — метрика op=speller, status=error")
        void recordsErrorMetricOnFeignException() {
            when(spellerClient.checkText(any(), any())).thenThrow(serverError());

            spellerService.getCorrectedText("recieve", "en");

            double calls = meterRegistry.counter(
                    "widevocab.yandex.calls", "op", "speller", "status", "error").count();
            assertThat(calls).isEqualTo(1.0);
        }

        /**
         * Если язык не поддерживается, метрика не пишется (клиент не вызывался).
         */
        @Test
        @DisplayName("неподдерживаемый язык — метрика не пишется")
        void doesNotRecordMetricWhenLanguageNotSupported() {
            spellerService.getCorrectedText("casa", "es");

            double calls = meterRegistry.counter(
                    "widevocab.yandex.calls", "op", "speller", "status", "ok").count();
            assertThat(calls).isEqualTo(0.0);
        }
    }

    private static YandexSpellerCorrection correction(int pos, int len, String word, List<String> suggestions) {
        YandexSpellerCorrection correction = new YandexSpellerCorrection();
        correction.setCode(1);
        correction.setPos(pos);
        correction.setLen(len);
        correction.setWord(word);
        correction.setS(suggestions);
        return correction;
    }

    private static FeignException serverError() {
        Request request = Request.create(
                Request.HttpMethod.GET,
                "https://speller.yandex.net/services/spellservice.json/checkText",
                new HashMap<>(),
                Request.Body.empty(),
                new RequestTemplate()
        );
        return new FeignException.InternalServerError("Internal Error", request, new byte[0], null);
    }
}
