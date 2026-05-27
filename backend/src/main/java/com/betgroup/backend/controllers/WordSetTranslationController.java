package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.wordset.WordSetTranslateRequest;
import com.betgroup.backend.dtos.wordset.WordSetTranslateResponse;
import com.betgroup.backend.service.WordSetTranslationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер перевода слов при создании набора.
 * Используется создателем набора для автозаполнения второго поля пары слов через Yandex Translate.
 */
@RestController
@RequestMapping("/api/word-sets")
@RequiredArgsConstructor
@Tag(name = "Перевод слов в наборе",
        description = "Перевод одного слова с указанной парой языков для автозаполнения формы создания набора.")
public class WordSetTranslationController {

    private final WordSetTranslationService wordSetTranslationService;

    /**
     * Переводит одно слово с указанного исходного языка на целевой.
     *
     * @param request слово и пара языков
     * @return переведённое слово
     */
    @Operation(summary = "Перевести слово при создании набора",
            description = "Принимает слово, исходный и целевой языки. Возвращает перевод через Yandex Translate "
                    + "с автокоррекцией опечаток. Оба языка должны быть из числа поддерживаемых для изучения "
                    + "и должны различаться. Доступно всем авторизованным пользователям.")
    @PostMapping("/translate")
    public ResponseEntity<WordSetTranslateResponse> translate(
            @Valid @RequestBody WordSetTranslateRequest request) {
        return ResponseEntity.ok(wordSetTranslationService.translate(request));
    }
}
