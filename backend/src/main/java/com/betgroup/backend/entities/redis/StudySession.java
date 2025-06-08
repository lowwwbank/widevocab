package com.betgroup.backend.entities.redis;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
@RedisHash("StudySession")
public class StudySession implements Serializable {
    @Id
    private Long userId;
    private List<StudyWord> studyWords = new ArrayList<>();
    private ExerciseStage currentStage;
    private Set<String> currentCompletedWords = new HashSet<>();
    private boolean isRepeat;
    private int skippedWordBatches;
}