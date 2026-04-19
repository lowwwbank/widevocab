package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.wordset.WordSetAddResponse;
import com.betgroup.backend.dtos.wordset.WordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.WordSetListResponse;
import com.betgroup.backend.dtos.wordset.WordSetRemoveResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.WordSetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.Explode;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер пользовательских операций с наборами слов.
 * Каталог, детали, добавление и удаление набора в/из словаря.
 */
@RestController
@RequestMapping("/api/word-sets")
@RequiredArgsConstructor
@Tag(name = "Наборы слов",
        description = "Каталог готовых наборов слов для пары языков пользователя и операции над ними.")
public class WordSetController {

    private final WordSetService wordSetService;

    /**
     * Возвращает каталог наборов для языковой пары пользователя.
     * Фильтры поддерживают множественные значения: повторяющиеся ключи в query
     * ({@code ?difficulty=BEGINNER&difficulty=ADVANCED}) объединяются через OR внутри поля
     * и AND между полями. Невалидные коды сложности и пустые строки категорий молча отбрасываются.
     *
     * @param userDetails данные текущего пользователя
     * @param difficulty  список кодов сложности (BEGINNER / INTERMEDIATE / ADVANCED); опционально
     * @param category    список категорий (свободные строки); опционально
     * @param page        номер страницы (с 0)
     * @param size        размер страницы
     * @return список наборов с метаданными пагинации
     */
    @Operation(summary = "Каталог наборов",
            description = "Возвращает глобальные наборы, отфильтрованные по языковой паре пользователя. "
                    + "Параметры difficulty и category допускают несколько значений (repeated params). "
                    + "Несколько значений одного поля — OR; между полями — AND.")
    @GetMapping
    public ResponseEntity<WordSetListResponse> getWordSets(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Список кодов сложности (BEGINNER, INTERMEDIATE, ADVANCED); допускает несколько значений",
                    explode = Explode.TRUE)
            @RequestParam(required = false) List<String> difficulty,
            @Parameter(description = "Список категорий (свободные строки); допускает несколько значений",
                    explode = Explode.TRUE)
            @RequestParam(required = false) List<String> category,
            @Parameter(description = "Номер страницы (с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы")
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(wordSetService.getWordSets(userDetails, difficulty, category, page, size));
    }

    /**
     * Возвращает детали набора с полным списком слов.
     *
     * @param userDetails данные текущего пользователя
     * @param id          идентификатор набора
     * @return детали набора
     */
    @Operation(summary = "Детали набора",
            description = "Возвращает полный список слов набора и признак isInDictionary на каждом слове.")
    @GetMapping("/{id}")
    public ResponseEntity<WordSetDetailsResponse> getWordSetDetails(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор набора", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(wordSetService.getWordSetDetails(userDetails, id));
    }

    /**
     * Добавляет набор в словарь пользователя.
     *
     * @param userDetails данные текущего пользователя
     * @param id          идентификатор набора
     * @return результат с addedCount и skippedDuplicates
     */
    @Operation(summary = "Добавить набор в словарь",
            description = "Копирует слова набора в словарь пользователя (со статусом NEW). "
                    + "Слова, уже имеющиеся в словаре, пропускаются, перевод пользователя сохраняется. "
                    + "Аудио переиспользуется из набора (shared).")
    @PostMapping("/{id}/add")
    public ResponseEntity<WordSetAddResponse> addSetToDictionary(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор набора", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(wordSetService.addSetToDictionary(userDetails, id));
    }

    /**
     * Удаляет набор из словаря пользователя.
     *
     * @param userDetails данные текущего пользователя
     * @param id          идентификатор набора
     * @return результат с removedCount
     */
    @Operation(summary = "Удалить набор из словаря",
            description = "Удаляет из словаря только слова, добавленные из набора "
                    + "(с проставленным word_set_id). Вручную добавленные слова не затрагиваются. "
                    + "Если слова из набора в активной сессии — сессия сбрасывается.")
    @DeleteMapping("/{id}/remove")
    public ResponseEntity<WordSetRemoveResponse> removeSetFromDictionary(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор набора", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(wordSetService.removeSetFromDictionary(userDetails, id));
    }
}
