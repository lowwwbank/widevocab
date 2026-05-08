package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.study.AddWordListResponse;
import com.betgroup.backend.dtos.study.SelectedWordsRequest;
import com.betgroup.backend.dtos.study.check_request.*;
import com.betgroup.backend.dtos.study.help_request.ListenWordHelpRequest;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.StudyService;
import com.betgroup.backend.service.StudySessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

/**
 * Контроллер для управления процессом изучения слов.
 * Предоставляет эндпоинты для получения экранов обучения, добавления слов,
 * проверки ответов в различных упражнениях и управления учебной сессией.
 */
@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
@Tag(name = "Изучение слов", description = "Эндпоинты для процесса изучения новых слов: экраны, упражнения, проверки ответов и управление сессией")
public class StudyController {
    private final StudyService studyService;
    private final StudySessionService studySessionService;

    /**
     * Возвращает следующий экран обучения для текущего пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param locale      локаль пользователя для локализации контента
     * @return следующий экран обучения или информацию о завершении сессии
     */
    @GetMapping("/next-screen")
    @Operation(
            summary = "Получить следующий экран обучения",
            description = "Возвращает следующий экран в процессе изучения новых слов. Тип экрана определяется автоматически на основе прогресса пользователя."
    )
    public ResponseEntity<?> nextScreen(@AuthenticationPrincipal CustomUserDetails userDetails, Locale locale) {
        return studyService.getNextScreen(userDetails, false, locale);
    }

    /**
     * Добавляет выбранные пользователем слова в очередь на изучение.
     *
     * @param userDetails   данные аутентифицированного пользователя
     * @param selectedWords запрос с выбранными словами для изучения
     * @return результат добавления слов
     */
    @PostMapping("/add-word/selected")
    @Operation(
            summary = "Добавить выбранные слова на изучение",
            description = "Принимает список слов, выбранных пользователем, и добавляет их в очередь на изучение."
    )
    public ResponseEntity<?> addWordsToStudy(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody SelectedWordsRequest selectedWords) {
        return studyService.addWordsToStudy(userDetails, selectedWords);
    }

    /**
     * Возвращает следующий список слов для выбора пользователем.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return список слов, доступных для добавления на изучение, и признак наличия следующих слов
     */
    @GetMapping("/add-word/next-list")
    @Operation(
            summary = "Получить следующий список слов для добавления",
            description = "Возвращает очередную порцию слов, из которых пользователь может выбрать слова для изучения, и признак наличия следующих слов."
    )
    public ResponseEntity<AddWordListResponse> getNextList(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(studyService.getNextList(userDetails));
    }

    /**
     * Проверяет ответ пользователя в упражнении «Вспомнить слово».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с ответом пользователя
     * @return результат проверки: правильно или нет
     */
    @PostMapping("/remember-word/check")
    @Operation(
            summary = "Проверить ответ в упражнении «Вспомнить слово»",
            description = "Проверяет, правильно ли пользователь вспомнил слово, и обновляет прогресс изучения."
    )
    public ResponseEntity<?> checkRememberWord(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody RememberWordCheckRequest request) {
        return studyService.checkRememberWord(userDetails, request);
    }

    /**
     * Проверяет ответ пользователя в упражнении «Выбрать ответ».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с выбранным вариантом ответа
     * @return результат проверки: правильно или нет
     */
    @PostMapping("/choose-answer/check")
    @Operation(
            summary = "Проверить ответ в упражнении «Выбрать ответ»",
            description = "Проверяет правильность выбранного варианта ответа и обновляет прогресс изучения."
    )
    public ResponseEntity<?> checkChooseAnswer(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody ChooseAnswerCheckRequest request) {
        return studyService.checkChooseAnswer(userDetails, request);
    }

    /**
     * Проверяет ответ пользователя в упражнении «Ввод написания».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с введённым пользователем написанием слова
     * @return результат проверки: правильно или нет
     */
    @PostMapping("/spelling-input/check")
    @Operation(
            summary = "Проверить ответ в упражнении «Ввод написания»",
            description = "Проверяет правильность написания слова, введённого пользователем, и обновляет прогресс изучения."
    )
    public ResponseEntity<?> checkSpellingInput(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody SpellingInputCheckRequest request) {
        return studyService.checkSpellingInput(userDetails, request);
    }

    /**
     * Проверяет ответ пользователя в упражнении «Прослушать слово».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с ответом пользователя после прослушивания
     * @return результат проверки: правильно или нет
     */
    @PostMapping("/listen-word/check")
    @Operation(
            summary = "Проверить ответ в упражнении «Прослушать слово»",
            description = "Проверяет правильность ответа после прослушивания произношения слова и обновляет прогресс изучения."
    )
    public ResponseEntity<?> checkListenWord(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody ListenWordCheckRequest request) {
        return studyService.checkListenWord(userDetails, request);
    }

    /**
     * Возвращает подсказку для упражнения «Прослушать слово».
     *
     * @param request запрос с идентификатором слова для получения подсказки
     * @return подсказка для текущего упражнения
     */
    @PostMapping("/listen-word/help")
    @Operation(
            summary = "Получить подсказку для упражнения «Прослушать слово»",
            description = "Возвращает подсказку, помогающую пользователю распознать прослушанное слово."
    )
    public ResponseEntity<?> getListenWordHelp(@RequestBody ListenWordHelpRequest request) {
        return studyService.getListenWordHelp(request);
    }

    /**
     * Проверяет ответ пользователя в упражнении «Составить пары».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с составленными парами слово-перевод
     * @return результат проверки: правильно или нет
     */
    @PostMapping("/make-pairs/check")
    @Operation(
            summary = "Проверить ответ в упражнении «Составить пары»",
            description = "Проверяет правильность составленных пар слово-перевод и обновляет прогресс изучения."
    )
    public ResponseEntity<?> checkMakePairs(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestBody MakePairsCheckRequest request) {
        return studyService.checkMakePairs(userDetails, request);
    }

    /**
     * Удаляет текущую учебную сессию пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return подтверждение удаления сессии
     */
    @DeleteMapping("/session")
    @Operation(
            summary = "Удалить учебную сессию",
            description = "Удаляет текущую учебную сессию пользователя. Используется для сброса прогресса текущей сессии."
    )
    public ResponseEntity<?> deleteStudySession(@AuthenticationPrincipal CustomUserDetails userDetails) {
        studySessionService.remove(userDetails.getUserId());
        return ResponseEntity.ok(new OkApiResponse());
    }
}
