package com.betgroup.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudyStatus {
    private int dailyWordGoal;
    private int learnedWordsToday;
    private int totalLearned;
    private int averagePacePerDay;
    private int totalInDictionary;
}
