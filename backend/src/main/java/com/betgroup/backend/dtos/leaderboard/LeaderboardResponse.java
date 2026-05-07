package com.betgroup.backend.dtos.leaderboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Ответ лидерборда моей лиги за текущую неделю.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Лидерборд моей лиги за текущую неделю")
public class LeaderboardResponse {

    @Schema(description = "Информация о моей текущей лиге")
    private LeagueSummary league;

    @Schema(description = "Начало текущей недели (UTC, понедельник)", example = "2026-04-20")
    private LocalDate weekStart;

    @Schema(description = "Конец текущей недели включительно (UTC, воскресенье)", example = "2026-04-26")
    private LocalDate weekEnd;

    @Schema(description = "Секунд до сброса недели (до понедельника 00:00 UTC)", example = "432000")
    private long secondsUntilReset;

    @Schema(description = "Топ-10 участников лиги за текущую неделю")
    private List<LeaderboardEntry> topEntries;

    @Schema(description = "Окно из 4 соседних строк вокруг меня (2 сверху, я, 1 снизу). Пустой массив, если я в топ-10")
    private List<LeaderboardEntry> windowEntries;

    @Schema(description = "Моя строка в лидерборде")
    private MyEntry myEntry;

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
    public static class MyEntry {

        @Schema(description = "Участвую ли я в недельном рейтинге (есть ли строка в user_weekly_xp за текущую неделю)",
                example = "true")
        private boolean participating;

        @Schema(description = "Мой ранг в лиге (1-based). null, если participating = false",
                example = "23", nullable = true)
        private Integer rank;

        @Schema(description = "Мой недельный XP. 0, если participating = false", example = "230")
        private int xp;

        @Schema(description = "Флаг: я в топ-10 (windowEntries пуст, моя строка подсвечена в topEntries). false, если participating = false")
        private boolean inTop;
    }
}
