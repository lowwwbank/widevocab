package com.betgroup.backend.entities.redis;

import lombok.Data;
import java.io.Serializable;

@Data
public class StudyWord implements Serializable {
    private String word;
    private String translation;
    private Long audioId;
}
