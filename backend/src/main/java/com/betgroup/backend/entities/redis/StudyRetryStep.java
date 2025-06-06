package com.betgroup.backend.entities.redis;

import lombok.Data;
import java.io.Serializable;

@Data
public class StudyRetryStep implements Serializable {
    private String word;
    private ExerciseStage stage;
}
