package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "user_dictionaries")
public class UserDictionary {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "daily_word_goal")
    private int dailyWordGoal;

    @Column(name = "learned_words_today")
    private int learnedWordsToday;

    @Column(name = "total_learned")
    private int totalLearned;

    @Column(name = "average_pace_per_day")
    private double averagePacePerDay;

    @Column(name = "total_in_dictionary")
    private int totalInDictionary;

    @Column(name = "learning_days")
    private int learningDays;
}
