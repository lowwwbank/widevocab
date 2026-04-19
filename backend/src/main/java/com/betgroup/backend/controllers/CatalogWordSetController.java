package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogUpdateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDeleteResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetListResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetResponse;
import com.betgroup.backend.service.CatalogWordSetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер админских операций над каталогом наборов слов.
 * Все эндпоинты требуют роль ADMIN.
 */
@RestController
@RequestMapping("/api/catalog/word-sets")
@RequiredArgsConstructor
@Tag(name = "Каталог наборов слов (админ)",
        description = "Управление глобальными наборами слов. Доступно только пользователям с ролью ADMIN.")
public class CatalogWordSetController {

    private final CatalogWordSetService catalogWordSetService;

    /**
     * Возвращает постраничный список всех глобальных наборов.
     *
     * @param page номер страницы (с 0)
     * @param size размер страницы
     * @return список наборов с метаданными пагинации
     */
    @Operation(summary = "Список всех наборов (админ)",
            description = "Возвращает постраничный список всех глобальных наборов для управления. "
                    + "В каждом элементе: базовые метаданные + usersCount (сколько юзеров добавило).")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<CatalogWordSetListResponse> getAllSets(
            @Parameter(description = "Номер страницы (с 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы")
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(catalogWordSetService.getAllSets(page, size));
    }

    /**
     * Возвращает полные данные набора для админской карточки/редактирования.
     * Без фильтрации по языковой паре пользователя.
     *
     * @param id идентификатор набора
     * @return детальный ответ с полным списком слов
     */
    @Operation(summary = "Получить набор по id (админ)",
            description = "Возвращает полные данные набора включая fullDescription, usersCount "
                    + "и полный список слов. Без фильтра по языковой паре. Только для ADMIN.")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<CatalogWordSetDetailsResponse> getWordSet(
            @Parameter(description = "Идентификатор набора")
            @PathVariable Long id) {
        return ResponseEntity.ok(catalogWordSetService.getWordSetDetails(id));
    }

    /**
     * Создаёт новый набор слов в каталоге.
     *
     * @param request данные нового набора
     * @return сводная информация о созданном наборе (201 Created)
     */
    @Operation(summary = "Создать набор (админ)",
            description = "Создаёт новый глобальный набор. "
                    + "Для TTS-языков аудио для каждого слова синтезируется при создании. "
                    + "Один запрос = один набор для пары (studyLanguage, nativeLanguage).")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<CatalogWordSetResponse> createSet(
            @Valid @RequestBody CatalogCreateWordSetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogWordSetService.createSet(request));
    }

    /**
     * Обновляет набор слов.
     *
     * @param id      идентификатор набора
     * @param request изменения
     * @return обновлённые данные
     */
    @Operation(summary = "Обновить набор (админ)",
            description = "Частичное обновление метаданных. Если передан {@code words} — выполняется "
                    + "полная замена слов (старые items удаляются, новые создаются). "
                    + "Скопированные в словари пользователей слова не затрагиваются.")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<CatalogWordSetResponse> updateSet(
            @Parameter(description = "Идентификатор набора", required = true)
            @PathVariable Long id,
            @Valid @RequestBody CatalogUpdateWordSetRequest request) {
        return ResponseEntity.ok(catalogWordSetService.updateSet(id, request));
    }

    /**
     * Удаляет набор из каталога.
     *
     * @param id идентификатор набора
     * @return результат с числом затронутых пользователей
     */
    @Operation(summary = "Удалить набор (админ)",
            description = "Удаляет набор и все его слова (каскадно), плюс записи о добавлении "
                    + "пользователями. Скопированные в словари пользователей слова не удаляются "
                    + "(для них обнуляется {@code word_set_id}).")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<CatalogWordSetDeleteResponse> deleteSet(
            @Parameter(description = "Идентификатор набора", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(catalogWordSetService.deleteSet(id));
    }
}
