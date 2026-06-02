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
     * Маркеры промахов: пара (слово, проверочная стадия), на которой был хотя бы
     * один промах.
     */
    private Set<MistakeMarker> mistakeMarkers = new HashSet<>();

    /** TTL сессии в секундах (24 часа). Обновляется при каждом save(). */
    @TimeToLive
    private Long expiration = 86400L;

    /**
     * Маркер промаха: слово + проверочная стадия, на которой произошёл промах.
     *
     * @param wordId идентификатор записи слова в словаре пользователя
     * @param stage  проверочная стадия, на которой был промах
     */
    public record MistakeMarker(Long wordId, ExerciseStage stage) implements Serializable {
    }

    /**
     * Число проверочных стадий, на которых слово промахнулось (0..N).
     * Задаёт тир качества слова и определяет XP/продвижение по интервалу на RESULT.
     *
     * @param wordId идентификатор записи слова
     * @return количество различных стадий с промахом для данного слова
     */
    public int mistakeStagesFor(Long wordId) {
        return (int) mistakeMarkers.stream()
                .filter(marker -> marker.wordId().equals(wordId))
                .count();
    }

    /**
     * Суммарное число (слово × стадия) промах-событий за сессию.
     * При значении 0 на RESULT начисляется perfect-session бонус.
     *
     * @return размер множества промах-маркеров
     */
    public int totalMistakeStageEvents() {
        return mistakeMarkers.size();
    }
}
