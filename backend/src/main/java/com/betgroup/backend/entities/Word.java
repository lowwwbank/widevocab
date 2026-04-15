package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность слова в словаре пользователя.
 * Хранит слово на изучаемом и родном языках, статус изучения, аудио и примеры использования.
 */
@Entity
@Data
@Table(name = "dictionary_words",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "study_lang_word", "user_lang_word", "study_language", "native_language"}))
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Идентификатор пользователя-владельца. */
    @Column(nullable = false, name = "user_id")
    private Long userId;

    /** Слово на родном языке пользователя (перевод). */
    @Column(nullable = false, name = "user_lang_word")
    private String userLangWord;

    /** Слово на изучаемом языке. */
    @Column(nullable = false, name = "study_lang_word")
    private String studyLangWord;

    /** Статус изучения слова. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WordStatus status;

    /** Количество повторений слова. */
    @Column(nullable = false, name = "repeat_count")
    private int repeatCount;

    /** Аудиозапись произношения слова. Может отсутствовать для слов, добавленных из готовых наборов — аудио подгружается лениво через WordAudioService.ensureAudio. */
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "audio_id")
    private WordAudio wordAudio;

    /** Примеры использования слова. */
    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WordExample> examples = new ArrayList<>();

    /** Время последней тренировки с этим словом. */
    @Column(name = "last_training")
    private Instant lastTraining;

    /** Время добавления слова в словарь. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Код изучаемого языка (en, ru, es, de, fr, it). */
    @Column(name = "study_language", nullable = false, length = 5)
    private String studyLanguage;

    /** Код нативного языка пользователя при добавлении слова (ru, en). */
    @Column(name = "native_language", nullable = false, length = 5)
    private String nativeLanguage;
}
