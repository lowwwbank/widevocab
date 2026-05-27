package com.betgroup.backend.entities.redis;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Учебная сессия пользователя, хранимая в Redis.
 * Содержит текущий этап, список изучаемых слов и прогресс выполнения упражнений.
 */
@Data
@RedisHash("StudySession")
public class StudySession implements Serializable {
    /** Идентификатор пользователя (ключ сессии). */
    @Id
    private Long userId;

    /** Код изучаемого языка сессии. */
    private String studyLanguage;

    /** Код нативного языка сессии. */
    private String nativeLanguage;

    /** Список слов текущей сессии. */
    private List<StudyWord> studyWords = new ArrayList<>();

    /** Текущий этап упражнения. */
    private ExerciseStage currentStage;

    /** Множество идентификаторов слов, завершённых на текущем этапе. */
    private Set<Long> currentCompletedWords = new HashSet<>();

    /** Признак режима повторения (true — повторение, false — изучение). */
    private boolean isRepeat;

    /** Количество пропущенных батчей слов при добавлении. */
    private int skippedWordBatches;

    /**
     * Количество правильных ответов на проверочных этапах (CHOOSE_ANSWER,
     * SPELLING_INPUT, LISTEN_WORD, MAKE_PAIRS). Используется на RESULT
     * для начисления XP: correctAnswersCount × perCorrectAnswer.
     */
    private int correctAnswersCount;

    /**
     * Количество ошибок на проверочных этапах. При значении 0 на RESULT
     * начисляется perfect session bonus.
     */
    private int mistakesCount;

    /** TTL сессии в секундах (24 часа). Обновляется при каждом save(). */
    @TimeToLive
    private Long expiration = 86400L;
}
