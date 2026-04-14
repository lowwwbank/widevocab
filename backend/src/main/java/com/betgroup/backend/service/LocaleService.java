package com.betgroup.backend.service;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Сервис управления локализацией.
 * Предоставляет списки нативных и изучаемых языков, проверяет их доступность.
 */
@Service
public class LocaleService {
    /** Языки интерфейса / нативные языки пользователя. */
    private static final Map<String, String> NATIVE_LANGUAGES = Map.of(
            "ru", "Русский",
            "en", "English"
    );

    /** Языки, доступные для изучения. */
    private static final Map<String, String> STUDY_LANGUAGES = Map.of(
            "en", "English",
            "ru", "Русский",
            "es", "Español",
            "de", "Deutsch",
            "fr", "Français",
            "it", "Italiano"
    );

    /** Языки, для которых бэкенд генерирует аудио через Yandex SpeechKit. */
    private static final Set<String> BACKEND_TTS_LANGUAGES = Set.of("en", "ru", "de");

    /**
     * Возвращает карту нативных языков (код → название).
     *
     * @return неизменяемая карта нативных языков
     */
    public Map<String, String> getNativeLanguages() {
        return NATIVE_LANGUAGES;
    }

    /**
     * Возвращает карту изучаемых языков (код → название).
     *
     * @return неизменяемая карта изучаемых языков
     */
    public Map<String, String> getStudyLanguages() {
        return STUDY_LANGUAGES;
    }

    /**
     * Проверяет, поддерживается ли указанный нативный язык.
     *
     * @param langCode код языка
     * @return true если язык поддерживается как нативный
     */
    public boolean isNativeLanguageSupported(String langCode) {
        return NATIVE_LANGUAGES.containsKey(langCode);
    }

    /**
     * Проверяет, поддерживается ли указанный изучаемый язык.
     *
     * @param langCode код языка
     * @return true если язык поддерживается для изучения
     */
    public boolean isStudyLanguageSupported(String langCode) {
        return STUDY_LANGUAGES.containsKey(langCode);
    }

    /**
     * Проверяет, доступна ли серверная озвучка (Yandex SpeechKit) для указанного языка.
     *
     * @param langCode код языка
     * @return true если бэкенд генерирует аудио для этого языка
     */
    public boolean hasBackendTts(String langCode) {
        return BACKEND_TTS_LANGUAGES.contains(langCode);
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
