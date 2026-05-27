package com.betgroup.backend.dtos.leaderboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Ответ лидерборда выбранной лиги за текущую неделю.
 * По умолчанию — текущая лига пользователя; через {@code ?leagueId} — любая другая.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Лидерборд выбранной лиги за текущую неделю")
public class LeaderboardResponse {

    @Schema(description = "Информация о просматриваемой лиге (по умолчанию — текущая лига пользователя)")
    private LeagueSummary league;

    @Schema(description = "true — открыта текущая лига пользователя; false — чужая. Сигнал ветки рендера",
            example = "true")
    private boolean viewingCurrentLeague;

    @Schema(description = "Полное количество участников выбранной лиги за текущую неделю", example = "147")
    private int participantsCount;

    @Schema(description = "Начало текущей недели (UTC, понедельник)", example = "2026-04-20")
    private LocalDate weekStart;

    @Schema(description = "Конец текущей недели включительно (UTC, воскресенье)", example = "2026-04-26")
    private LocalDate weekEnd;

    @Schema(description = "Секунд до сброса недели (до понедельника 00:00 UTC)", example = "432000")
    private long secondsUntilReset;

    @Schema(description = "Топ-10 участников лиги за текущую неделю")
    private List<LeaderboardEntry> topEntries;

    @Schema(description = "Окно из 4 соседних строк вокруг меня (2 сверху, я, 1 снизу). " +
            "Пустой массив, если я в топ-10 или если открыта чужая лига")
    private List<LeaderboardEntry> windowEntries;

    @Schema(description = "Моя позиция в лидерборде. Нейтральная (inWeeklyRanking=false, rank=null, xp=0) " +
            "при просмотре чужой лиги — поле значимо только при viewingCurrentLeague=true")
    private MyRanking myRanking;

    /**
     * Краткая информация о лиге, переиспользуется в {@link MyLeaderboardCardResponse}.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Краткая информация о лиге")
    public static class LeagueSummary {

        @Schema(description = "Идентификатор лиги", example = "2")
        private Long id;

        @Schema(description = "Название лиги (локализованное)", example = "Silver")
        private String name;

        @Schema(description = "Цвет лиги в hex-формате", example = "#C0C0C0")
        private String color;

        @Schema(description = "Emoji-иконка лиги", example = "🥈")
        private String icon;
    }

    /**
     * Строка лидерборда. Используется как в topEntries, так и в windowEntries.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Строка лидерборда")
    public static class LeaderboardEntry {

        @Schema(description = "Ранг в лиге (1-based)", example = "1")
        private int rank;

        @Schema(description = "Идентификатор пользователя", example = "42")
        private Long userId;

        @Schema(description = "Отображаемое имя. Если в профиле пусто — \"User #<id>\"", example = "Alex")
        private String name;

        @Schema(description = "URL аватара. Nullable, если аватар не загружен",
                example = "/uploads/avatars/uuid.png", nullable = true)
        private String avatarUrl;

        @Schema(description = "Недельный XP пользователя", example = "1240")
        private int xp;
    }

    /**
     * Моя позиция в лидерборде.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Моя позиция в лидерборде")
    public static class MyRanking {

        @Schema(description = "Участвую ли я в недельном рейтинге", example = "true")
        private boolean inWeeklyRanking;

        @Schema(description = "Мой ранг в лиге (1-based)", example = "23", nullable = true)
        private Integer rank;

        @Schema(description = "Мой недельный XP", example = "230")
        private int xp;

        @Schema(description = "Флаг: я в топ-10 (windowEntries пуст, моя строка подсвечена в topEntries)")
        private boolean inTop;
    }
}
