package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Сущность аудиозаписи произношения слова.
 * Хранит бинарные данные аудиофайла, формат и длительность.
 */
@Entity
@Data
@Table(name = "word_audio")
public class WordAudio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Бинарные данные аудиофайла. */
    @Column(name = "audio_data", nullable = false)
    private byte[] audioData;

    /** Формат аудиофайла (например, mp3). */
    @Column
    private String format;

    /** Длительность аудио в секундах. */
    @Column
    private double duration;

    /** Связанное слово. */
    @OneToOne(mappedBy = "wordAudio")
    private Word word;

}
