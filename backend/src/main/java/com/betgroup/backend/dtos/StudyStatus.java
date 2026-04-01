package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Статистика изучения слов пользователем.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Статистика изучения слов пользователем")
public class StudyStatus {

    @Schema(description = "Дневная цель по количеству слов")
    private int dailyWordGoal;

    @Schema(description = "Количество выученных слов за сегодня")
    private int learnedWordsToday;

    @Schema(description = "Общее количество выученных слов")
    private int totalLearned;

    @Schema(description = "Средний темп изучения слов в день")
    private int averagePacePerDay;

    @Schema(description = "Общее количество слов в словаре")
    private int totalInDictionary;
}
