package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность готового набора слов.
 * Набор привязан к конкретной языковой паре (studyLanguage + nativeLanguage).
 * Глобальные наборы имеют ownerId = null, пользовательские — id владельца.
 */
@Entity
@Data
@Table(name = "word_set")
public class WordSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Название набора. */
    @Column(nullable = false)
    private String name;

    /** Краткое описание набора. */
    @Column(name = "short_description", nullable = false, length = 500)
    private String shortDescription;

    /** Полное описание набора. */
    @Column(name = "full_description", columnDefinition = "TEXT")
    private String fullDescription;

    /** Код изучаемого языка набора. */
    @Column(name = "study_language", nullable = false, length = 5)
    private String studyLanguage;

    /** Код нативного языка набора. */
    @Column(name = "native_language", nullable = false, length = 5)
    private String nativeLanguage;

    /** Уровень сложности. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    /** Категория набора. Хранится в БД как имя константы ({@code .name()}), фронту отдаётся через {@link Category#getValue()}. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private Category category;

    /** Количество слов в наборе. */
    @Column(name = "word_count", nullable = false)
    private int wordCount;

    /** URL обложки набора. */
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    /** Идентификатор владельца. NULL — глобальный набор. */
    @Column(name = "owner_id")
    private Long ownerId;

    /** Время создания набора. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Слова набора. */
    @OneToMany(mappedBy = "wordSet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WordSetItem> items = new ArrayList<>();
}
