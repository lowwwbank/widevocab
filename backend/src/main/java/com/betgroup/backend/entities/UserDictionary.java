package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Сущность словаря пользователя.
 * Хранит статистику изучения: дневную цель, количество выученных слов, средний темп.
 */
@Entity
@Data
@Table(name = "user_dictionaries")
public class UserDictionary {
    @Id
    @Column(name = "user_id")
    private Long userId;

    /** Связанный пользователь. */
    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    /** Дневная цель по количеству слов. */
    @Column(name = "daily_word_goal")
    private int dailyWordGoal;

    /** Количество выученных слов за сегодня. */
    @Column(name = "learned_words_today")
    private int learnedWordsToday;

    /** Общее количество выученных слов. */
    @Column(name = "total_learned")
    private int totalLearned;

    /** Средний темп изучения слов в день. */
    @Column(name = "average_pace_per_day")
    private double averagePacePerDay;

    /** Общее количество слов в словаре. */
    @Column(name = "total_in_dictionary")
    private int totalInDictionary;

    /** Количество дней обучения. */
    @Column(name = "learning_days")
    private int learningDays;
}
