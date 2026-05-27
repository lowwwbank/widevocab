package com.betgroup.backend.controllers;

import com.betgroup.backend.dtos.OkApiResponse;
import com.betgroup.backend.dtos.leaderboard.LeaderboardResponse;
import com.betgroup.backend.dtos.leaderboard.MyLeaderboardCardResponse;
import com.betgroup.backend.security.CustomUserDetails;
import com.betgroup.backend.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер лидерборда. Все эндпоинты доступны ролям USER и ADMIN.
 * Пользователь может смотреть рейтинг любой лиги — по умолчанию открывается его текущая,
 * через {@code ?leagueId} можно переключиться на любую другую. Лидерборд — общий на все пары языков.
 */
@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@Tag(name = "Лидерборд", description = "Лидерборд лиги за текущую неделю, мини-карточка и подтверждение уведомлений")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    /**
     * Возвращает топ-10 выбранной лиги за текущую неделю и окно вокруг меня — только при
     * просмотре своей текущей лиги. Без параметра — лидерборд текущей лиги пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param leagueId    идентификатор просматриваемой лиги (null = текущая лига пользователя)
     * @return ответ с лидербордом выбранной лиги
     */
    @GetMapping
    @Operation(
            summary = "Получить лидерборд лиги",
            description = "Возвращает топ-10 участников выбранной лиги за текущую неделю "
                    + "(отсчёт с понедельника 00:00 UTC). Без параметра leagueId возвращается лидерборд "
                    + "текущей лиги пользователя. С параметром — лидерборд указанной лиги, в том числе "
                    + "недостижимой по прогрессу (просмотр любой лиги допустим). "
                    + "При просмотре своей лиги дополнительно возвращаются окно из 4 соседних строк вокруг "
                    + "пользователя (если не в топ-10) и его myRanking. При просмотре чужой лиги "
                    + "windowEntries=[] и myRanking нейтральный (inWeeklyRanking=false, rank=null, xp=0). "
                    + "Несуществующий или некорректный leagueId — 400. "
                    + "Сортировка: xp DESC, user_id ASC (детерминированная)."
    )
    public ResponseEntity<LeaderboardResponse> getLeaderboard(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) Long leagueId) {
        return leaderboardService.getLeaderboard(userDetails, leagueId);
    }

    /**
     * Возвращает мини-карточку: лига, ранг, недельный XP, all-time XP, pending-уведомление.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return ответ с мини-карточкой
     */
    @GetMapping("/me")
    @Operation(
            summary = "Получить мини-карточку лидерборда",
            description = "Возвращает сводку: текущая лига, ранг в лиге за текущую неделю, "
                    + "недельный XP, all-time XP и pending-уведомление о новой лиге (если пользователь "
                    + "перешёл в лигу выше и ему ещё не показали модалку). После показа модалки "
                    + "фронт должен вызвать POST /api/leaderboard/notification/seen."
    )
    public ResponseEntity<MyLeaderboardCardResponse> getMyMiniCard(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return leaderboardService.getMyMiniCard(userDetails);
    }

    /**
     * Подтверждает показ модалки-уведомления о переходе в новую лигу.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return OkApiResponse с ok=true
     */
    @PostMapping("/notification/seen")
    @Operation(
            summary = "Подтвердить показ уведомления о новой лиге",
            description = "Проставляет users.last_seen_league_id = current_league_id. "
                    + "Вызывается после закрытия модалки LeagueUpModal на фронте. "
                    + "Идемпотентная операция — повторный вызов безопасен."
    )
    public ResponseEntity<OkApiResponse> markNotificationSeen(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return leaderboardService.markNotificationSeen(userDetails);
    }
}
