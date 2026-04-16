package com.betgroup.backend.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

/**
 * Факт добавления набора слов в словарь пользователя.
 * Уникальна пара (userId, wordSetId).
 */
@Entity
@Data
@Table(name = "user_word_set",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "word_set_id"}))
public class UserWordSet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Идентификатор пользователя. */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /** Идентификатор добавленного набора. */
    @Column(name = "word_set_id", nullable = false)
    private Long wordSetId;

    /** Время добавления набора. */
    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;
}
