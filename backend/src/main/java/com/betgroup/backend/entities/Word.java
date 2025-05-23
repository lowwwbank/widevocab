package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "dictionary_words")
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "user_id")
    private Long userId;

    @Column(nullable = false, name = "lang_from")
    private String langFrom;

    @Column(nullable = false, name = "lang_to")
    private String langTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WordStatus status;

    @Column(nullable = false, name = "repeat_count")
    private int repeatCount;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "audio_id", nullable = false)
    private WordAudio wordAudio;

    @OneToMany(mappedBy = "word", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WordExample> examples = new ArrayList<>();
}