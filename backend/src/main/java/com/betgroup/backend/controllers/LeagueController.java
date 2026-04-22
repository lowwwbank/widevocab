package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.leaderboard.LeaguesResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер справочника лиг. Возвращает все 6 лиг и прогресс пользователя до следующей.
 */
@RestController
@RequestMapping("/api/leagues")
@RequiredArgsConstructor
@Tag(name = "Лиги", description = "Справочник лиг лидерборда и прогресс пользователя")
public class LeagueController {

    private final LeaderboardService leaderboardService;

    /**
     * Возвращает справочник всех лиг и прогресс пользователя до следующей лиги.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return ответ со списком лиг
     */
    @GetMapping
    @Operation(
            summary = "Получить список всех лиг",
            description = "Возвращает все 6 лиг из справочника (от низшей к высшей), "
                    + "идентификатор моей текущей лиги, мой all-time XP и XP до следующей лиги. "
                    + "Для наивысшей лиги xpToNextLeague и nextLeagueId равны null. "
                    + "Список лиг кешируется в памяти бэка (@PostConstruct)."
    )
    public ResponseEntity<LeaguesResponse> getLeagues(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return leaderboardService.getLeagues(userDetails);
    }
}
