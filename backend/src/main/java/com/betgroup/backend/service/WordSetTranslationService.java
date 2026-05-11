package com.betgroup.backend.service;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.dtos.wordset.WordSetTranslateResponse;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Сервис перевода слов при создании набора.
 * Используется создателем набора для автозаполнения второго поля пары
 * (изучаемое слово ↔ перевод на нативный язык).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WordSetTranslationService {

    private final YandexApiService yandexApiService;
    private final YandexSpellerService yandexSpellerService;
    private final WordSetTranslationValidator validator;

    /**
     * Переводит указанное слово в целевой язык через Yandex Translate и
     * затем проверяет исходный текст в Speller. Валидация языковой пары
     * делегирована в {@link WordSetTranslationValidator}. Speller тихо
     * возвращает {@code null} для языков вне {@code ru/en} или при недоступности
     * сервиса — перевод от этого не страдает.
     *
     * @param request запрос с текстом и парой языков
     * @return переведённое слово + опционально исправленный исходный текст
     * @throws UnsupportedLanguageException если язык не поддерживается или source совпадает с target
     */
    public WordSetTranslateResponse translate(WordSetTranslateRequest request) {
        validator.validate(request);
        String translated = yandexApiService.translate(
                request.getText(),
                request.getSourceLanguageCode(),
                request.getTargetLanguageCode(),
                true);
        return new WordSetTranslateResponse(translated, resolveCorrectedSource(request));
    }

    /**
     * Дёргает Speller для исходного текста, заглатывая все runtime-ошибки.
     * Speller {@link YandexSpellerService} уже сам отдаёт {@link java.util.Optional#empty()}
     * на {@code FeignException} и неподдерживаемых языках, но любая другая
     * runtime-проблема не должна ронять перевод.
     */
    private String resolveCorrectedSource(WordSetTranslateRequest request) {
        try {
            return yandexSpellerService
                    .getCorrectedText(request.getText(), request.getSourceLanguageCode())
                    .orElse(null);
        } catch (RuntimeException e) {
            log.warn("Yandex Speller вернул ошибку, продолжаем без correctedSource: {}", e.getMessage());
            return null;
        }
    }
}
