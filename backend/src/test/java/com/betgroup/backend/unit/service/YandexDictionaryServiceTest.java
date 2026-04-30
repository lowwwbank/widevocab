package com.betgroup.backend.unit.service;

import com.betgroup.backend.dtos.yandex.YandexDictionaryResponse;
import com.betgroup.backend.service.YandexDictionaryClient;
import com.betgroup.backend.service.YandexDictionaryService;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Юнит-тесты для YandexDictionaryService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("YandexDictionaryService: юнит-тесты")
class YandexDictionaryServiceTest {

    @Mock
    private YandexDictionaryClient dictionaryClient;

    private MeterRegistry meterRegistry;
    private YandexDictionaryService dictionaryService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        dictionaryService = new YandexDictionaryService(dictionaryClient, meterRegistry);
        ReflectionTestUtils.setField(dictionaryService, "apiKey", "test-key");
    }

    @Nested
    @DisplayName("lookupTranslations")
    class LookupTranslations {

        /**
         * Из каждой словарной статьи берётся первый перевод; разные части речи дают разные варианты.
         */
        @Test
        @DisplayName("разные части речи — по первому переводу с каждой")
        void returnsFirstTranslationPerPartOfSpeech() {
            YandexDictionaryResponse response = response(
                    definition("fire", "noun", translation("огонь"), translation("пламя"), translation("пожар")),
                    definition("fire", "verb", translation("стрелять"), translation("уволить"))
            );
            when(dictionaryClient.lookup(eq("test-key"), eq("en-ru"), eq("fire"), any()))
                    .thenReturn(response);

            List<String> result = dictionaryService.lookupTranslations("fire", "en", "ru");

            assertThat(result).containsExactly("огонь", "стрелять");
        }

        /**
         * Если несколько словарных статей с одинаковой pos (омонимы) — берётся только первая.
         */
        @Test
        @DisplayName("дублирующиеся части речи — берётся только первая")
        void deduplicatesByPartOfSpeech() {
            YandexDictionaryResponse response = response(
                    definition("fire", "noun", translation("огонь")),
                    definition("fire", "noun", translation("пожар")),
                    definition("fire", "verb", translation("стрелять"))
            );
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(response);

            List<String> result = dictionaryService.lookupTranslations("fire", "en", "ru");

            assertThat(result).containsExactly("огонь", "стрелять");
        }

        /**
         * Языковая пара должна формироваться как "from-to", флаг MORPHO=4.
         */
        @Test
        @DisplayName("передаёт языковую пару в формате from-to и флаг MORPHO=4")
        void sendsLanguagePairInDashFormatAndMorphoFlag() {
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(emptyResponse());

            dictionaryService.lookupTranslations("fire", "en", "ru");

            ArgumentCaptor<String> langCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<Integer> flagsCaptor = ArgumentCaptor.forClass(Integer.class);
            verify(dictionaryClient).lookup(eq("test-key"), langCaptor.capture(), eq("fire"), flagsCaptor.capture());
            assertThat(langCaptor.getValue()).isEqualTo("en-ru");
            assertThat(flagsCaptor.getValue()).isEqualTo(4);
        }

        /**
         * Пустой def — пустой результат.
         */
        @Test
        @DisplayName("пустой def — пустой список")
        void emptyDefReturnsEmptyList() {
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(emptyResponse());

            List<String> result = dictionaryService.lookupTranslations("zzzz", "en", "ru");

            assertThat(result).isEmpty();
        }

        /**
         * Null def — пустой результат, без NPE.
         */
        @Test
        @DisplayName("null def — пустой список")
        void nullDefReturnsEmptyList() {
            YandexDictionaryResponse response = new YandexDictionaryResponse();
            response.setDef(null);
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(response);

            List<String> result = dictionaryService.lookupTranslations("fire", "en", "ru");

            assertThat(result).isEmpty();
        }

        /**
         * Def с null tr пропускается.
         */
        @Test
        @DisplayName("def с null tr — пропускается")
        void nullTrInDefIsSkipped() {
            YandexDictionaryResponse.Definition emptyDef = new YandexDictionaryResponse.Definition();
            emptyDef.setText("fire");
            emptyDef.setPos("noun");
            emptyDef.setTr(null);
            YandexDictionaryResponse response = response(
                    emptyDef,
                    definition("fire", "verb", translation("стрелять"))
            );
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(response);

            List<String> result = dictionaryService.lookupTranslations("fire", "en", "ru");

            assertThat(result).containsExactly("стрелять");
        }

        /**
         * Null-ответ клиента не приводит к NPE.
         */
        @Test
        @DisplayName("клиент вернул null — пустой список")
        void nullResponseReturnsEmptyList() {
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(null);

            List<String> result = dictionaryService.lookupTranslations("fire", "en", "ru");

            assertThat(result).isEmpty();
        }

        /**
         * FeignException перехватывается, чтобы вызывающая сторона могла применить fallback.
         */
        @Test
        @DisplayName("FeignException — пустой список, без проброса исключения")
        void feignExceptionReturnsEmptyList() {
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenThrow(notFoundException());

            List<String> result = dictionaryService.lookupTranslations("fire", "ru", "it");

            assertThat(result).isEmpty();
        }

        /**
         * На успехе пишется метрика calls со status=ok.
         */
        @Test
        @DisplayName("успех — метрика calls со status=ok")
        void recordsOkMetricOnSuccess() {
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenReturn(emptyResponse());

            dictionaryService.lookupTranslations("fire", "en", "ru");

            double calls = meterRegistry.counter(
                    "widevocab.yandex.calls", "op", "dictionary", "status", "ok").count();
            assertThat(calls).isEqualTo(1.0);
        }

        /**
         * При FeignException пишется метрика calls со status=error.
         */
        @Test
        @DisplayName("FeignException — метрика calls со status=error")
        void recordsErrorMetricOnFeignException() {
            when(dictionaryClient.lookup(any(), any(), any(), any())).thenThrow(notFoundException());

            dictionaryService.lookupTranslations("fire", "ru", "it");

            double errorCalls = meterRegistry.counter(
                    "widevocab.yandex.calls", "op", "dictionary", "status", "error").count();
            assertThat(errorCalls).isEqualTo(1.0);
        }
    }

    private static YandexDictionaryResponse emptyResponse() {
        YandexDictionaryResponse response = new YandexDictionaryResponse();
        response.setDef(Collections.emptyList());
        return response;
    }

    private static YandexDictionaryResponse response(YandexDictionaryResponse.Definition... defs) {
        YandexDictionaryResponse response = new YandexDictionaryResponse();
        response.setDef(List.of(defs));
        return response;
    }

    private static YandexDictionaryResponse.Definition definition(String text, String pos,
                                                                  YandexDictionaryResponse.Translation... translations) {
        YandexDictionaryResponse.Definition def = new YandexDictionaryResponse.Definition();
        def.setText(text);
        def.setPos(pos);
        def.setTr(List.of(translations));
        return def;
    }

    private static YandexDictionaryResponse.Translation translation(String text) {
        YandexDictionaryResponse.Translation tr = new YandexDictionaryResponse.Translation();
        tr.setText(text);
        return tr;
    }

    private static FeignException notFoundException() {
        Request request = Request.create(
                Request.HttpMethod.GET,
                "https://dictionary.yandex.net/api/v1/dicservice.json/lookup",
                new HashMap<>(),
                Request.Body.empty(),
                new RequestTemplate()
        );
        return new FeignException.NotFound("Not Found", request, new byte[0], null);
    }
}
