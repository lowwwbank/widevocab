package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * Сущность словаря пользователя для конкретной языковой пары.
 * Хранит stateful-статистику: дневную цель, количество выученных слов за сегодня,
 * средний темп, количество дней обучения и дату последнего сброса дневного счётчика.
 * Количество слов в словаре и количество выученных выводятся из dictionary_words
 * (см. UserDictionaryStatsService).
 */
@Entity
@Data
@Table(name = "user_dictionaries")
public class UserDictionary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Идентификатор пользователя-владельца. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Код изучаемого языка. */
    @Column(name = "study_language", nullable = false, length = 5)
    private String studyLanguage;

    /** Код нативного языка пользователя. */
    @Column(name = "native_language", nullable = false, length = 5)
    private String nativeLanguage;

    /** Дневная цель по количеству слов. */
    @Column(name = "daily_word_goal")
    private int dailyWordGoal;

    /** Количество выученных слов за сегодня. Сбрасывается лениво при смене last_reset_date. */
    @Column(name = "learned_words_today")
    private int learnedWordsToday;

    /** Средний темп изучения слов в день. */
    @Column(name = "average_pace_per_day")
    private double averagePacePerDay;

    /** Количество дней обучения. */
    @Column(name = "learning_days")
    private int learningDays;

    /** Дата последнего сброса дневного счётчика. null — сброс ещё не выполнялся. */
    @Column(name = "last_reset_date")
    private LocalDate lastResetDate;

    /**
     * Дата последнего начисления XP за закрытый дневной план.
     * Гарантирует, что +dailyGoal XP начисляется один раз в сутки на языковую пару.
     */
    @Column(name = "goal_met_date")
    private LocalDate goalMetDate;
}
