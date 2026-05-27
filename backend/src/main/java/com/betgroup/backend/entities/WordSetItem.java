package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Слово из готового набора.
 * Аудиозапись может быть привязана к нескольким WordSetItem и Word одновременно (ManyToOne).
 */
@Entity
@Data
@Table(name = "word_set_item")
public class WordSetItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Набор, которому принадлежит слово. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_set_id", nullable = false)
    private WordSet wordSet;

    /** Слово на изучаемом языке набора. */
    @Column(name = "study_lang_word", nullable = false)
    private String studyLangWord;

    /** Перевод на нативный язык набора. */
    @Column(name = "user_lang_word", nullable = false)
    private String userLangWord;

    /** Аудиозапись произношения. NULL для non-TTS языков. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "audio_id")
    private WordAudio audio;
}
