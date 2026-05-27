package com.betgroup.backend.cofig;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Коэффициенты XP-формулы лидерборда.
 * Значения задаются в application.properties (префикс leaderboard.xp),
 * при отсутствии используются дефолты.
 */
@Data
@ConfigurationProperties("leaderboard.xp")
public class LeaderboardXpProperties {

    /** XP за один правильный ответ на проверочном этапе. */
    private int perCorrectAnswer = 3;

    /** XP за первый переход слова NEW → LEARNING. */
    private int wordToLearning = 15;

    /** XP за каждое слово в repeat-сессии. */
    private int wordReviewed = 10;

    /** XP-бонус за полное освоение слова (LEARNING → LEARNED). */
    private int wordMastered = 50;

    /** XP-бонус за сессию без ошибок. */
    private int perfectSession = 25;

    /** XP-бонус за выполнение дневного плана по языковой паре. */
    private int dailyGoal = 50;
}
