package com.betgroup.backend.controllers;

import com.betgroup.backend.service.TranslationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для получения переводов интерфейса на указанный язык.
 * Возвращает набор ключей и значений для локализации фронтенда.
 */
@RestController
@RequestMapping("/api/translate")
@RequiredArgsConstructor
@Tag(name = "Переводы", description = "Эндпоинт для получения переводов интерфейса на заданный язык")
public class TranslationController {
    private final TranslationService translationService;

    /**
     * Возвращает все переводы интерфейса для указанного языка.
     *
     * @param lang код языка (например, «en», «ru»)
     * @return набор ключей и значений переводов для запрошенного языка
     */
    @GetMapping("/{lang}")
    @Operation(
            summary = "Получить переводы для языка",
            description = "Возвращает все ключи и значения переводов интерфейса для указанного языкового кода."
    )
    public ResponseEntity<?> getTranslation(@PathVariable String lang) {
        return translationService.getTranslation(lang);
    }
}
