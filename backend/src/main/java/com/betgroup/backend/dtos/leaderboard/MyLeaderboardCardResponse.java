package com.betgroup.backend.dtos.leaderboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Мини-карточка лидерборда: используется на дашборде и для показа
 * модалки LeagueUpModal при наличии pending-уведомления.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Мини-карточка лидерборда текущего пользователя")
public class MyLeaderboardCardResponse {

    @Schema(description = "Моя текущая лига")
    private LeaderboardResponse.LeagueSummary league;

    @Schema(description = "Участвую ли я в недельном рейтинге", example = "true")
    private boolean participating;

    @Schema(description = "Мой ранг в лиге за текущую неделю (1-based). null, если participating = false",
            example = "23", nullable = true)
    private Integer rank;

    @Schema(description = "Мой недельный XP. 0, если participating = false", example = "230")
    private int weeklyXp;

    @Schema(description = "Мой all-time XP (определяет лигу)", example = "870")
    private long totalXp;

    @Schema(description = "Лига, о переходе в которую ещё не уведомили. Null — уведомлений нет",
            nullable = true)
    private LeaderboardResponse.LeagueSummary pendingLeagueNotification;
}
