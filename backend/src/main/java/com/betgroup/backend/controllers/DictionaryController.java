package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.WordAudio;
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
    public ResponseEntity<DictionaryListResponse> getDictionary(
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
     * @param word        слово для удаления
     * @param locale      локаль для локализации ответа
     * @return результат операции удаления
     */
    @Operation(
            summary = "Удалить слово из словаря",
            description = "Удаляет указанное слово из словаря текущего пользователя. "
                    + "Локаль используется для локализации сообщения в ответе."
    )
    @DeleteMapping("/word")
    public ResponseEntity<SuccessApiResponse> deleteWord(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово для удаления") @RequestParam String word,
            Locale locale) {
        return dictionaryService.deleteWord(userDetails, word, locale);
    }

    /**
     * Возвращает примеры использования слова из словаря пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово, для которого запрашиваются примеры
     * @return список примеров использования слова
     */
    @Operation(
            summary = "Получить примеры использования слова",
            description = "Возвращает все примеры использования указанного слова из словаря текущего пользователя."
    )
    @GetMapping("/word/examples")
    public ResponseEntity<WordExamplesDto> getWordExamples(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово для получения примеров") @RequestParam String word) {
        return dictionaryService.getWordExamples(userDetails, word);
    }

    /**
     * Добавляет новый пример использования слова в словарь пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово, к которому добавляется пример
     * @param example     объект с текстом примера и переводом
     * @return добавленный пример использования
     */
    @Operation(
            summary = "Добавить пример использования слова",
            description = "Добавляет новый пример использования для указанного слова в словаре текущего пользователя."
    )
    @PostMapping("/word/examples")
    public ResponseEntity<WordExamplesDto.Example> addWordExample(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово, к которому добавляется пример") @RequestParam String word,
            @RequestBody WordExamplesDto.Example example) {
        return dictionaryService.addWordExample(userDetails, word, example);
    }

    /**
     * Изменяет перевод слова в словаре пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово, для которого меняется перевод
     * @param request     новый перевод слова
     * @return обновлённый перевод
     */
    @Operation(
            summary = "Изменить перевод слова",
            description = "Заменяет текущий перевод указанного слова на новый в словаре текущего пользователя."
    )
    @PutMapping("/word/translation")
    public ResponseEntity<ChangeTranslationResponse> changeTranslation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово для изменения перевода") @RequestParam String word,
            @RequestBody AddTranslationRequest request) {
        return dictionaryService.changeTranslation(userDetails, word, request);
    }

    /**
     * Возвращает метаданные аудиозаписи произношения слова из словаря текущего пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово, для которого запрашивается аудио
     * @return метаданные аудиозаписи
     */
    @Operation(
            summary = "Получить аудио произношения слова",
            description = "Возвращает метаданные аудиозаписи произношения слова из словаря текущего пользователя. "
                    + "Аудио кешируется в БД: при первом запросе синтезируется через Yandex TTS, "
                    + "последующие запросы возвращают сохранённую запись."
    )
    @GetMapping("/word/audio")
    public ResponseEntity<WordAudio> getAudio(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Parameter(description = "Слово для получения аудио") @RequestParam String word) {
        return dictionaryService.getAudio(userDetails, word);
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
