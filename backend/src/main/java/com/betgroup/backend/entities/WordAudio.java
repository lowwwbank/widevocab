package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "word_audio")
public class WordAudio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "audio_data", nullable = false)
    private byte[] audioData;

    @Column
    private String format;

    @Column
    private double duration;

    @OneToOne(mappedBy = "wordAudio")
    private Word word;

}