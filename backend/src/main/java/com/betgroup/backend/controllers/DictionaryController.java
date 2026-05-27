package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.*;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.DictionaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

/**
 * Контроллер для работы со словарём пользователя.
 * Предоставляет эндпоинты для просмотра, удаления слов, управления примерами использования,
 * изменения переводов и получения аудиозаписей произношения.
 */
@RestController
@RequestMapping("/api/dictionary")
@RequiredArgsConstructor
@Tag(name = "Словарь", description = "Операции со словарём пользователя: просмотр, удаление слов, примеры, переводы и аудио")
public class DictionaryController {
    private final DictionaryService dictionaryService;

    /**
     * Возвращает список слов из словаря текущего пользователя с пагинацией и сортировкой.
     *
     * @param offset      смещение от начала списка
     * @param limit       максимальное количество возвращаемых слов
     * @param sortBy      поле сортировки (по умолчанию — status)
     * @param userDetails данные аутентифицированного пользователя
     * @return список слов словаря с мета-информацией
     */
    @Operation(
            summary = "Получить список слов словаря",
            description = "Возвращает слова из словаря текущего пользователя с поддержкой пагинации и сортировки. "
                    + "По умолчанию сортировка выполняется по статусу слова."
    )
    @GetMapping("/list")
    public DictionaryListResponse getDictionary(
            @Parameter(description = "Смещение от начала списка") @RequestParam int offset,
            @Parameter(description = "Максимальное количество слов") @RequestParam int limit,
            @Parameter(description = "Поле сортировки (по умолчанию status)") @RequestParam(defaultValue = "status") String sortBy,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        return dictionaryService.getDictionary(offset, limit, sortBy, userDetails);
    }

    /**
     * Удаляет слово из словаря текущего пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова в словаре пользователя
     * @param locale      локаль для локализации ответа
     * @return результат операции удаления
     */
    @Operation(
            summary = "Удалить слово из словаря",
            description = "Удаляет запись словаря текущего пользователя по её идентификатору. "
                    + "Локаль используется для локализации сообщения в ответе."
    )
    @DeleteMapping("/word/{wordId}")
    public ResponseEntity<SuccessApiResponse> deleteWord(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор слова в словаре пользователя") @PathVariable Long wordId,
            Locale locale) {
        return dictionaryService.deleteWord(userDetails, wordId, locale);
    }

    /**
     * Возвращает примеры использования слова из словаря пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова в словаре пользователя
     * @return список примеров использования слова
     */
    @Operation(
            summary = "Получить примеры использования слова",
            description = "Возвращает все примеры использования записи словаря по её идентификатору."
    )
    @GetMapping("/word/{wordId}/examples")
    public ResponseEntity<WordExamplesDto> getWordExamples(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор слова в словаре пользователя") @PathVariable Long wordId) {
        return dictionaryService.getWordExamples(userDetails, wordId);
    }

    /**
     * Добавляет новый пример использования слова в словарь пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова в словаре пользователя
     * @param example     объект с текстом примера и переводом
     * @return добавленный пример использования
     */
    @Operation(
            summary = "Добавить пример использования слова",
            description = "Добавляет новый пример использования к записи словаря по её идентификатору."
    )
    @PostMapping("/word/{wordId}/examples")
    public ResponseEntity<WordExamplesDto.Example> addWordExample(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор слова в словаре пользователя") @PathVariable Long wordId,
            @RequestBody WordExamplesDto.Example example) {
        return dictionaryService.addWordExample(userDetails, wordId, example);
    }

    /**
     * Удаление примера использования слова из словаря пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова, которому должен принадлежать пример
     * @param exampleId   идентификатор удаляемого примера
     * @param locale      локаль для локализации ответа
     * @return результат операции удаления
     */
    @Operation(
            summary = "Удалить пример использования слова",
            description = "Удаляет пример по его идентификатору. Если пример не принадлежит указанному слову — 404."
    )
    @DeleteMapping("/word/{wordId}/examples/{exampleId}")
    public ResponseEntity<SuccessApiResponse> deleteWordExample(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор слова в словаре пользователя") @PathVariable Long wordId,
            @Parameter(description = "Идентификатор примера использования") @PathVariable Long exampleId,
            Locale locale) {
        return dictionaryService.deleteWordExample(userDetails, wordId, exampleId, locale);
    }

    /**
     * Изменяет перевод слова в словаре пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова в словаре пользователя
     * @param request     новый перевод слова
     * @return обновлённый перевод
     */
    @Operation(
            summary = "Изменить перевод слова",
            description = "Заменяет текущий перевод записи словаря по её идентификатору."
    )
    @PutMapping("/word/{wordId}/translation")
    public ResponseEntity<ChangeTranslationResponse> changeTranslation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор слова в словаре пользователя") @PathVariable Long wordId,
            @RequestBody AddTranslationRequest request) {
        return dictionaryService.changeTranslation(userDetails, wordId, request);
    }

    /**
     * Возвращает метаданные аудиозаписи произношения слова из словаря текущего пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова в словаре пользователя
     * @return метаданные аудиозаписи
     */
    @Operation(
            summary = "Получить аудио произношения слова",
            description = "Возвращает метаданные аудиозаписи произношения записи словаря по её идентификатору. "
                    + "Аудио кешируется в БД: при первом запросе синтезируется через Yandex TTS, "
                    + "последующие запросы возвращают сохранённую запись."
    )
    @GetMapping("/word/{wordId}/audio")
    public ResponseEntity<?> getAudio(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Идентификатор слова в словаре пользователя") @PathVariable Long wordId) {
        return dictionaryService.getAudio(userDetails, wordId);
    }

    /**
     * Возвращает аудиофайл произношения по идентификатору записи.
     *
     * @param audioId идентификатор аудиозаписи
     * @return аудиофайл в виде бинарных данных
     */
    @Operation(
            summary = "Получить аудиофайл по идентификатору",
            description = "Возвращает бинарный аудиофайл произношения слова по его идентификатору."
    )
    @GetMapping("/word/audio/{audioId}")
    public ResponseEntity<?> getAudioFileById(
            @Parameter(description = "Идентификатор аудиозаписи") @PathVariable Long audioId) {
        return dictionaryService.getAudioFileById(audioId);
    }
}
