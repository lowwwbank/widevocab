package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Сущность примера использования слова.
 * Хранит предложение-пример и его перевод.
 */
@Entity
@Data
@Table(name = "word_examples")
public class WordExample {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Предложение-пример на изучаемом языке. */
    @Column(nullable = false)
    private String sentence;

    /** Перевод предложения-примера. */
    @Column
    private String translation;

    /** Связанное слово. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "word_id", nullable = false)
    private Word word;
}
