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

    /** XP за первый переход слова NEW → LEARNING (0–1 промах-стадия). */
    private int wordToLearning = 15;

    /** XP за первый переход NEW → LEARNING при 2 промах-стадиях (сниженная награда). */
    private int wordToLearningReduced = 10;

    /** XP за чистое повторение слова в repeat-сессии (advance). */
    private int wordReviewed = 10;

    /** XP за повторение слова с одной мелкой ошибкой (hold — слово остаётся LEARNING). */
    private int wordReviewedHeld = 5;

    /** XP-бонус за полное освоение слова (repeatCount достиг 9 при чистом advance). */
    private int wordMastered = 50;

    /** XP-бонус за сессию без единого промаха. */
    private int perfectSession = 50;

    /** XP-бонус за сессию, где у всех слов не более одной промах-стадии. */
    private int goodSession = 25;

    /** XP-бонус за выполнение дневного плана по языковой паре. */
    private int dailyGoal = 50;
}
