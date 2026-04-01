package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.WordStateChange;
import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.WordsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для поиска слов и управления их статусом изучения.
 * Позволяет искать слова, добавлять их на изучение и задавать пользовательские переводы.
 */
@RestController
@RequestMapping("/api/words")
@RequiredArgsConstructor
@Tag(name = "Слова", description = "Поиск слов, изменение статуса изучения и добавление пользовательских переводов")
public class WordsController {
    private final WordsService wordsService;

    /**
     * Выполняет поиск слов по текстовому запросу.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param query       поисковый запрос (слово или его часть)
     * @return результаты поиска с найденными словами
     */
    @Operation(
            summary = "Поиск слов",
            description = "Выполняет поиск слов по текстовому запросу. Возвращает список найденных слов с переводами."
    )
    @GetMapping("/search")
    public ResponseEntity<WordsSearchResponse> getWordsSearch(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Поисковый запрос (слово или его часть)") String query) {
        return wordsService.getWordsSearch(userDetails, query);
    }

    /**
     * Изменяет статус изучения слова для текущего пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param query       слово, статус которого изменяется
     * @param wordState   новый статус изучения слова
     * @return результат операции
     */
    @Operation(
            summary = "Изменить статус изучения слова",
            description = "Изменяет статус изучения указанного слова для текущего пользователя. "
                    + "Позволяет добавить слово на изучение или изменить его текущий статус."
    )
    @PostMapping("/add-study")
    public ResponseEntity<OkApiResponse> changeWordStatus(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово для изменения статуса") String query,
            @RequestBody WordStateChange wordState) {
        return wordsService.changeWordStatus(userDetails, query, wordState);
    }

    /**
     * Добавляет пользовательский перевод для указанного слова.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param query       слово, для которого добавляется перевод
     * @param translation текст перевода
     * @return результат операции
     */
    @Operation(
            summary = "Добавить перевод слова",
            description = "Добавляет пользовательский перевод для указанного слова в словарь текущего пользователя."
    )
    @PostMapping("/add-translate")
    public ResponseEntity<OkApiResponse> addTranslation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово для добавления перевода") String query,
            @Parameter(description = "Текст перевода") String translation) {
        return wordsService.addTranslation(userDetails, query, translation);
    }
}
