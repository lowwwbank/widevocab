package com.betgroup.backend.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Статистика изучения слов пользователем для текущей языковой пары.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Статистика изучения слов пользователем для текущей языковой пары")
public class StudyStatus {

    @Schema(description = "Дневная цель по количеству слов")
    private int dailyWordGoal;

    @Schema(description = "Количество выученных слов за сегодня")
    private int learnedWordsToday;

    @Schema(description = "Общее количество выученных слов (status = LEARNED)")
    private int totalLearned;

    @Schema(description = "Средний темп изучения слов в день")
    private int averagePacePerDay;

    @Schema(description = "Общее количество слов в словаре для текущей языковой пары")
    private int totalInDictionary;

    @Schema(description = "Количество слов, готовых к повторению (status = LEARNING)")
    private int wordsToRepeat;
}
