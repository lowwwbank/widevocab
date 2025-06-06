package com.betgroup.backend.entities.redis;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.io.Serializable;
import java.util.List;
import java.util.Queue;

@Data
@RedisHash("StudySession")
public class StudySession implements Serializable {
    @Id
    private Long userId;
    private List<StudyWord> studyWords;
    private ExerciseStage currentStage;
    private int currentWordIndex;
    private Queue<StudyRetryStep> retryQueue;
    private boolean inRetryPhase;
}