package com.betgroup.backend.entities.redis;

import lombok.Data;
import java.io.Serializable;

/**
 * Слово в учебной сессии.
 * Хранит текст слова, перевод и идентификатор аудиозаписи.
 */
@Data
public class StudyWord implements Serializable {
    /** Идентификатор записи слова в словаре пользователя (PK dictionary_words.id). */
    private Long wordId;

    /** Слово на изучаемом языке. */
    private String word;

    /** Перевод слова на родной язык. */
    private String translation;

    /** Идентификатор аудиозаписи произношения. */
    private Long audioId;
}
