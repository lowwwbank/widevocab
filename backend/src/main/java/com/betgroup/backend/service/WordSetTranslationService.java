package com.betgroup.backend.service;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.dtos.wordset.WordSetTranslateResponse;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Сервис перевода слов при создании набора.
 * Используется создателем набора для автозаполнения второго поля пары
 * (изучаемое слово ↔ перевод на нативный язык). Делегирует вызов в Yandex Translate
 * с включённой автокоррекцией опечаток (speller=true).
 */
@Service
@RequiredArgsConstructor
public class WordSetTranslationService {

    private final YandexApiService yandexApiService;
    private final WordSetTranslationValidator validator;

    /**
     * Переводит указанное слово в целевой язык через Yandex Translate.
     * Валидация языковой пары делегирована в {@link WordSetTranslationValidator}.
     *
     * @param request запрос с текстом и парой языков
     * @return переведённое слово
     * @throws UnsupportedLanguageException если язык не поддерживается или source совпадает с target
     */
    public WordSetTranslateResponse translate(WordSetTranslateRequest request) {
        validator.validate(request);
        String translated = yandexApiService.translate(
                request.getText(),
                request.getSourceLanguageCode(),
                request.getTargetLanguageCode(),
                true);
        return new WordSetTranslateResponse(translated);
    }
}
