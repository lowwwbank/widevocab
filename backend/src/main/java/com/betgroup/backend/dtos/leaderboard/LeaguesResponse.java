package com.betgroup.backend.dtos.leaderboard;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Справочник лиг и прогресс текущего пользователя.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Список всех лиг и мой прогресс")
public class LeaguesResponse {

    @Schema(description = "Идентификатор моей текущей лиги", example = "2")
    private Long currentLeagueId;

    @Schema(description = "Мой all-time XP", example = "870")
    private long totalXp;

    @Schema(description = "Список всех лиг от низшей к высшей (по sort_order)")
    private List<LeagueInfo> leagues;

    @Schema(description = "XP до следующей лиги. Null — если я в наивысшей лиге",
            example = "1130", nullable = true)
    private Long xpToNextLeague;

    @Schema(description = "Идентификатор следующей лиги. Null — если я в наивысшей лиге",
            example = "3", nullable = true)
    private Long nextLeagueId;

    /**
     * Полная информация о лиге для справочника на фронте.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Информация о лиге")
    public static class LeagueInfo {

        @Schema(description = "Идентификатор лиги", example = "2")
        private Long id;

        @Schema(description = "Название лиги (локализованное)", example = "Silver")
        private String name;

        @Schema(description = "Минимальный all-time XP для попадания в лигу", example = "500")
        private long minTotalXp;

        @Schema(description = "Цвет лиги в hex-формате", example = "#C0C0C0")
        private String color;

        @Schema(description = "Emoji-иконка лиги", example = "🥈")
        private String icon;
    }
}
