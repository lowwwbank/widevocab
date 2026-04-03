package com.betgroup.backend.service;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

/**
 * Сервис управления локализацией.
 * Предоставляет список поддерживаемых языков и проверяет их доступность.
 */
@Service
public class LocaleService {
    private static final Map<String, String> SUPPORTED_LANGUAGES = Map.of(
            "ru", "Русский",
            "en", "English",
            "de", "Deutsch",
            "el", "Ελληνικά",
            "es", "Español",
            "it", "Italiano",
            "pt", "Português"
    );

    /**
     * Возвращает карту поддерживаемых языков (код → название).
     *
     * @return неизменяемая карта поддерживаемых языков
     */
    public Map<String, String> getSupportedLanguages() {
        return SUPPORTED_LANGUAGES;
    }

    /**
     * Проверяет, поддерживается ли указанный язык.
     *
     * @param langCode код языка для проверки
     * @return true если язык поддерживается
     */
    public boolean isSupported(String langCode) {
        return SUPPORTED_LANGUAGES.containsKey(langCode);
    }

    /**
     * Возвращает объект {@link Locale} для указанного кода языка.
     *
     * @param langCode код языка
     * @return объект Locale
     */
    public Locale getLocale(String langCode) {
        return Locale.forLanguageTag(langCode);
    }
}
