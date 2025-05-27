package com.betgroup.backend.service;

import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Map;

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

    public Map<String, String> getSupportedLanguages() {
        return SUPPORTED_LANGUAGES;
    }

    public boolean isSupported(String langCode) {
        return SUPPORTED_LANGUAGES.containsKey(langCode);
    }

    public Locale getLocale(String langCode) {
        return Locale.forLanguageTag(langCode);
    }
}
