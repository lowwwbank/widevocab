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

    @Lob // обозначает, что поле большое (Large Object)
    @Column(name = "base64_audio", nullable = false, columnDefinition = "TEXT")
    private String base64Audio;

    @Column
    private String format;

    @Column
    private double duration;

    @OneToOne(mappedBy = "wordAudio")
    private Word word;

}