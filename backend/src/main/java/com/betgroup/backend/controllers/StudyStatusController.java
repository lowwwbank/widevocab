package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.UserDictionaryStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для получения статуса изучения слов пользователем.
 * Предоставляет информацию о текущем прогрессе обучения.
 */
@RestController
@RequestMapping("/api/study-status")
@RequiredArgsConstructor
@Tag(name = "Статус изучения", description = "Эндпоинт для получения текущего статуса и прогресса изучения слов пользователем")
public class StudyStatusController {
    private final UserDictionaryStatsService userDictionaryStatsService;

    /**
     * Возвращает текущий статус изучения слов для аутентифицированного пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return статус изучения с информацией о прогрессе
     */
    @GetMapping
    @Operation(
            summary = "Получить статус изучения",
            description = "Возвращает текущий статус изучения слов: количество изученных, в процессе и ожидающих повторения."
    )
    public ResponseEntity<StudyStatus> getStudyStatus(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return userDictionaryStatsService.getStudyStatus(userDetails);
    }
}
