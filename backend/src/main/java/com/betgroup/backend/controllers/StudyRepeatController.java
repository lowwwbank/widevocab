package com.betgroup.backend.controllers;

import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.StudyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

/**
 * Контроллер для управления процессом повторения изученных слов.
 * Предоставляет эндпоинты для получения экранов повторения.
 */
@RestController
@RequestMapping("/api/study-repeat")
@RequiredArgsConstructor
@Tag(name = "Повторение слов", description = "Эндпоинты для процесса повторения ранее изученных слов")
public class StudyRepeatController {
    private final StudyService studyService;

    /**
     * Возвращает следующий экран повторения для текущего пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param locale      локаль пользователя для локализации контента
     * @return следующий экран повторения или информацию о завершении сессии
     */
    @GetMapping("/next-screen")
    @Operation(
            summary = "Получить следующий экран повторения",
            description = "Возвращает следующий экран в процессе повторения изученных слов. Тип экрана определяется автоматически на основе прогресса пользователя."
    )
    public ResponseEntity<?> getNextScreen(@AuthenticationPrincipal CustomUserDetails userDetails, Locale locale) {
        return studyService.getNextScreen(userDetails, true, locale);
    }
}
