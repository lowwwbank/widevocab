package com.betgroup.backend.service;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Валидатор запросов на перевод слова при создании набора.
 * Проверяет, что оба указанных языка поддерживаются для изучения и различаются.
 */
@Service
@RequiredArgsConstructor
public class WordSetTranslationValidator {

    private final LocaleService localeService;

    /**
     * Валидирует языковую пару запроса. Источник и цель должны быть из числа поддерживаемых
     * для изучения языков и различаться между собой.
     *
     * @param request запрос на перевод
     * @throws UnsupportedLanguageException если язык не поддерживается или source совпадает с target
     */
    public void validate(WordSetTranslateRequest request) {
        String source = request.getSourceLanguageCode();
        String target = request.getTargetLanguageCode();

        if (!localeService.isStudyLanguageSupported(source)) {
            throw new UnsupportedLanguageException(
                    "Source-язык не поддерживается: " + source);
        }
        if (!localeService.isStudyLanguageSupported(target)) {
            throw new UnsupportedLanguageException(
                    "Target-язык не поддерживается: " + target);
        }
        if (source.equals(target)) {
            throw new UnsupportedLanguageException(
                    "Source и target языки совпадают: " + source);
        }
    }
}
