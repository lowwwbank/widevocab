package com.betgroup.backend.service;

import com.betgroup.backend.dtos.yandex.YandexDetectLangRequest;
import com.betgroup.backend.dtos.yandex.YandexDetectLangResponse;
import com.betgroup.backend.dtos.yandex.YandexTranslateRequest;
import com.betgroup.backend.dtos.yandex.YandexTranslateResponse;
import com.betgroup.backend.exception_handling.YandexApiException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Optional;

/**
 * Сервис взаимодействия с Yandex API.
 * Обеспечивает перевод текста, определение языка и синтез речи.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class YandexApiService {
    private final RestTemplate restTemplate;
    private final MeterRegistry meterRegistry;

    @Value("${yandex.translate.url}")
    private String translateUrl;
    @Value("${yandex.detect.lang.url}")
    private String detectLangUrl;
    @Value("${yandex.synthesize.url}")
    private String synthesizeUrl;
    @Value("${yandex.api.key}")
    private String apiKey;
    @Value("${yandex.folder.id}")
    private String folderId;

    /**
     * Переводит текст с одного языка на другой через Yandex Translate API.
     *
     * @param word     текст для перевода
     * @param langFrom исходный язык
     * @param langTo   целевой язык
     * @return переведённый текст
     * @throws YandexApiException если перевод не удался
     */
    public String translate(String word, String langFrom, String langTo) {
        return translate(word, langFrom, langTo, false);
    }

    /**
     * Переводит текст с одного языка на другой через Yandex Translate API с опциональной автокоррекцией опечаток.
     *
     * @param word     текст для перевода
     * @param langFrom исходный язык
     * @param langTo   целевой язык
     * @param speller  включить ли автоматическую коррекцию опечаток в исходном тексте перед переводом
     * @return переведённый текст
     * @throws YandexApiException если перевод не удался
     */
    public String translate(String word, String langFrom, String langTo, boolean speller) {
        return recordYandex("translate", () -> {
            log.debug("Перевод слова '{}' с {} на {} (speller={})", word, langFrom, langTo, speller);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Api-Key " + apiKey);

            YandexTranslateRequest request = new YandexTranslateRequest();
            request.setFolderId(folderId);
            request.setSourceLanguageCode(langFrom);
            request.setTargetLanguageCode(langTo);
            request.setTexts(List.of(word));
            if (speller) {
                request.setSpeller(true);
            }

            HttpEntity<YandexTranslateRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<YandexTranslateResponse> response =
                    restTemplate.exchange(translateUrl, HttpMethod.POST, entity, YandexTranslateResponse.class);

            String result = Optional.ofNullable(response.getBody())
                    .flatMap(r -> r.getTranslations().stream().findFirst())
                    .map(YandexTranslateResponse.Translation::getText)
                    .orElseThrow(() -> {
                        log.error("Не удалось перевести слово '{}' с {} на {}", word, langFrom, langTo);
                        return new YandexApiException(YandexApiException.ErrorCode.TRANSLATION_FAILED);
                    });

            log.debug("Перевод '{}' -> '{}'", word, result);
            return result;
        });
    }

    /**
     * Определяет язык текста через Yandex Translate API.
     *
     * @param text текст для определения языка
     * @return код определённого языка
     * @throws YandexApiException если определение языка не удалось
     */
    public String detectLanguage(String text) {
        return recordYandex("detect", () -> {
            log.debug("Определение языка текста: '{}'", text);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("Authorization", "Api-Key " + apiKey);

            YandexDetectLangRequest request = new YandexDetectLangRequest();
            request.setFolderId(folderId);
            request.setText(text);

            HttpEntity<YandexDetectLangRequest> entity = new HttpEntity<>(request, headers);

            ResponseEntity<YandexDetectLangResponse> response =
                    restTemplate.exchange(detectLangUrl, HttpMethod.POST, entity, YandexDetectLangResponse.class);

            String lang = Optional.ofNullable(response.getBody())
                    .map(YandexDetectLangResponse::getLanguageCode)
                    .orElseThrow(() -> {
                        log.error("Не удалось определить язык текста: '{}'", text);
                        return new YandexApiException(YandexApiException.ErrorCode.LANG_DETECTION_FAILED);
                    });

            log.debug("Определён язык: {} для текста: '{}'", lang, text);
            return lang;
        });
    }

    private static final java.util.Map<String, String> TTS_VOICES = java.util.Map.of(
            "en", "john",
            "ru", "alena",
            "de", "lea"
    );

    /**
     * Полные локаль-коды для Yandex SpeechKit v1. Параметр {@code lang} требует формат
     * вида {@code ru-RU}, а не короткий {@code ru} — иначе валидация «voice ↔ lang»
     * падает (например, голос alena объявлен Ru-only и не матчится с lang=ru).
     */
    private static final java.util.Map<String, String> TTS_LANGS = java.util.Map.of(
            "en", "en-US",
            "ru", "ru-RU",
            "de", "de-DE"
    );

    /**
     * Синтезирует произношение слова через Yandex SpeechKit API.
     *
     * @param word слово для синтеза
     * @param lang код языка (en, ru, de)
     * @return бинарные данные MP3-файла
     * @throws YandexApiException если синтез не удался
     */
    public byte[] synthesizeWord(String word, String lang) {
        return recordYandex("tts", () -> {
            log.debug("Синтез речи для слова: '{}', язык: {}", word, lang);

            String voice = TTS_VOICES.get(lang);
            if (voice == null) {
                log.error("Озвучка не поддерживается для языка: {}", lang);
                throw new YandexApiException(YandexApiException.ErrorCode.SYNTHESIS_FAILED);
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.add("Authorization", "Api-Key " + apiKey);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("text", word);
            body.add("lang", TTS_LANGS.get(lang));
            body.add("voice", voice);
            body.add("speed", "0.9");
            body.add("format", "mp3");
            body.add("folderId", folderId);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<byte[]> response = restTemplate.postForEntity(
                    synthesizeUrl,
                    request,
                    byte[].class
            );

            if (response.getStatusCode().is2xxSuccessful()) {
                log.debug("Аудио синтезировано для слова: '{}'", word);
                return response.getBody();
            } else {
                log.error("Ошибка синтеза речи для слова '{}', статус: {}", word, response.getStatusCode());
                throw new YandexApiException(YandexApiException.ErrorCode.SYNTHESIS_FAILED);
            }
        });
    }

    private <T> T recordYandex(String op, java.util.function.Supplier<T> call) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String status = "ok";
        try {
            return call.get();
        } catch (RuntimeException e) {
            status = "error";
            throw e;
        } finally {
            sample.stop(meterRegistry.timer("widevocab.yandex.latency", "op", op, "status", status));
            meterRegistry.counter("widevocab.yandex.calls", "op", op, "status", status).increment();
        }
    }

}
